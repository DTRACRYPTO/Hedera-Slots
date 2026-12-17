// SPDX-License-Identifier: MIT
// Copyright (c) 2016 Safeth Ministries. All rights reserved.
pragma solidity ^0.8.24;

import {IHederaTokenService, IPrngSystemContract} from "./interfaces/IHederaTokenService.sol";

/**
 * @title AureliaSlotsVault
 * @author Safeth Ministries
 * @notice Multi-game, multi-HTS-token slot machine vault for Hedera Smart Contract Service (HSCS).
 * @dev Security properties:
 *  - Hedera HTS Precompile (0x167) with strict int64 bounds validation & responseCode == 22 checks.
 *  - Two-step commit-reveal combined with Hedera PRNG (0x169) and cross-block finality.
 *  - Solvency-checked reserve & locked-liability accounting (house cannot withdraw locked liability).
 *  - Checks-Effects-Interactions (CEI) with mutex ReentrancyGuard.
 *  - Two-step Ownable2Step governance + Pausable circuit breaker + player timeout refund.
 */
contract AureliaSlotsVault {
    // -------------------------------------------------------------------------
    // Constants & Immutables
    // -------------------------------------------------------------------------
    string public constant COPYRIGHT = "Copyright (c) 2016 Safeth Ministries";

    address public constant HTS_PRECOMPILE = address(0x167);
    address public constant PRNG_PRECOMPILE = address(0x169);

    int64 private constant HEDERA_SUCCESS = 22;
    int64 private constant HEDERA_TOKEN_ALREADY_ASSOCIATED = 194;

    uint256 private constant NOT_ENTERED = 1;
    uint256 private constant ENTERED = 2;

    uint256 public constant REFUND_TIMEOUT = 1 hours;
    uint8 public constant GAME_AURELIA_777 = 0;
    uint8 public constant GAME_SAFETH_TEMPLE = 1;
    uint8 public constant GAME_HEDERA_NEON = 2;

    // -------------------------------------------------------------------------
    // Types
    // -------------------------------------------------------------------------
    struct TokenConfig {
        bool allowed;
        uint64 minBetPerLine;
        uint64 maxBetPerLine;
        uint64 maxPayoutCap;
    }

    struct SpinRound {
        address player;
        address token;
        uint8 gameId;
        uint8 activeLines;
        int64 betPerLine;
        int64 totalBet;
        int64 maxLiability;
        bytes32 clientCommitHash;
        uint64 commitBlock;
        uint64 commitTimestamp;
        bool settled;
    }

    // -------------------------------------------------------------------------
    // State Variables
    // -------------------------------------------------------------------------
    uint256 private _reentrancyStatus;
    address public owner;
    address public pendingOwner;
    bool public paused;

    uint256 public nextRoundId = 1;

    mapping(address => TokenConfig) public tokenConfigs;
    mapping(address => uint256) public houseReserve;
    mapping(address => uint256) public lockedLiability;
    mapping(address => uint256) public jackpotPool;
    mapping(uint256 => SpinRound) public rounds;

    // -------------------------------------------------------------------------
    // Events
    // -------------------------------------------------------------------------
    event OwnershipTransferStarted(address indexed previousOwner, address indexed newOwner);
    event OwnershipTransferred(address indexed previousOwner, address indexed newOwner);
    event Paused(address indexed account);
    event Unpaused(address indexed account);
    event TokenConfigured(
        address indexed token,
        bool allowed,
        uint64 minBetPerLine,
        uint64 maxBetPerLine,
        uint64 maxPayoutCap
    );
    event ReserveDeposited(address indexed token, address indexed sender, uint256 amount);
    event ReserveWithdrawn(address indexed token, address indexed to, uint256 amount);
    event SpinCommitted(
        uint256 indexed roundId,
        address indexed player,
        address indexed token,
        uint8 gameId,
        uint8 activeLines,
        int64 totalBet,
        bytes32 clientCommitHash
    );
    event SpinSettled(
        uint256 indexed roundId,
        address indexed player,
        address indexed token,
        uint8 gameId,
        uint256 payout,
        bool jackpotWon,
        bytes32 entropySeed
    );
    event SpinRefunded(uint256 indexed roundId, address indexed player, address indexed token, int64 amount);

    // -------------------------------------------------------------------------
    // Errors
    // -------------------------------------------------------------------------
    error Unauthorized();
    error ContractPaused();
    error ReentrancyBlocked();
    error InvalidAddress();
    error InvalidGame();
    error InvalidLines();
    error TokenNotAllowed();
    error InvalidBetRange();
    error InsufficientHouseSolvency();
    error Int64BoundsExceeded();
    error HtsCallFailed(int64 responseCode);
    error RoundAlreadySettled();
    error SameBlockSettlementForbidden();
    error InvalidRevealSecret();
    error RefundTimeoutNotReached();
    error InvalidConfig();

    // -------------------------------------------------------------------------
    // Modifiers
    // -------------------------------------------------------------------------
    modifier onlyOwner() {
        if (msg.sender != owner) revert Unauthorized();
        _;
    }

    modifier whenNotPaused() {
        if (paused) revert ContractPaused();
        _;
    }

    modifier nonReentrant() {
        if (_reentrancyStatus == ENTERED) revert ReentrancyBlocked();
        _reentrancyStatus = ENTERED;
        _;
        _reentrancyStatus = NOT_ENTERED;
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------
    constructor() {
        owner = msg.sender;
        _reentrancyStatus = NOT_ENTERED;
        emit OwnershipTransferred(address(0), msg.sender);
    }

    // -------------------------------------------------------------------------
    // Two-Step Ownership & Circuit Breaker
    // -------------------------------------------------------------------------
    function transferOwnership(address newOwner) external onlyOwner {
        if (newOwner == address(0)) revert InvalidAddress();
        pendingOwner = newOwner;
        emit OwnershipTransferStarted(owner, newOwner);
    }

    function acceptOwnership() external {
        if (msg.sender != pendingOwner) revert Unauthorized();
        address prev = owner;
        owner = pendingOwner;
        pendingOwner = address(0);
        emit OwnershipTransferred(prev, owner);
    }

    function pause() external onlyOwner {
        paused = true;
        emit Paused(msg.sender);
    }

    function unpause() external onlyOwner {
        paused = false;
        emit Unpaused(msg.sender);
    }

    // -------------------------------------------------------------------------
    // HTS Token Management & Reserve Accounting
    // -------------------------------------------------------------------------
    function configureToken(
        address token,
        bool allowed,
        uint64 minBetPerLine,
        uint64 maxBetPerLine,
        uint64 maxPayoutCap
    ) external onlyOwner nonReentrant {
        if (token == address(0)) revert InvalidAddress();
        if (minBetPerLine == 0 || maxBetPerLine < minBetPerLine || maxPayoutCap < maxBetPerLine) {
            revert InvalidConfig();
        }

        if (allowed) {
            (int64 checkCode, bool isValidToken) = IHederaTokenService(HTS_PRECOMPILE).isToken(token);
            if (checkCode != HEDERA_SUCCESS || !isValidToken) {
                revert HtsCallFailed(checkCode);
            }
            int64 assocCode = IHederaTokenService(HTS_PRECOMPILE).associateToken(address(this), token);
            if (assocCode != HEDERA_SUCCESS && assocCode != HEDERA_TOKEN_ALREADY_ASSOCIATED) {
                revert HtsCallFailed(assocCode);
            }
        }

        tokenConfigs[token] = TokenConfig({
            allowed: allowed,
            minBetPerLine: minBetPerLine,
            maxBetPerLine: maxBetPerLine,
            maxPayoutCap: maxPayoutCap
        });

        emit TokenConfigured(token, allowed, minBetPerLine, maxBetPerLine, maxPayoutCap);
    }

    function depositReserve(address token, int64 amount) external onlyOwner nonReentrant {
        if (!tokenConfigs[token].allowed) revert TokenNotAllowed();
        if (amount <= 0) revert InvalidBetRange();

        // Effects first
        houseReserve[token] += uint256(uint64(amount));

        // Interaction
        _safeHtsTransfer(token, msg.sender, address(this), amount);
        emit ReserveDeposited(token, msg.sender, uint256(uint64(amount)));
    }

    function withdrawReserve(address token, int64 amount) external onlyOwner nonReentrant {
        if (amount <= 0) revert InvalidBetRange();
        uint256 uAmount = uint256(uint64(amount));
        if (houseReserve[token] <= lockedLiability[token]) revert InsufficientHouseSolvency();
        uint256 freeLiquidity = houseReserve[token] - lockedLiability[token];
        if (uAmount > freeLiquidity) revert InsufficientHouseSolvency();

        // Effects first
        houseReserve[token] -= uAmount;

        // Interaction
        _safeHtsTransfer(token, address(this), msg.sender, amount);
        emit ReserveWithdrawn(token, msg.sender, uAmount);
    }

    // -------------------------------------------------------------------------
    // Two-Step Provably Fair Slot Gameplay
    // -------------------------------------------------------------------------
    /**
     * @notice Step 1: Player commits to a spin hash and escrows HTS tokens.
     * @param gameId 0 = Aurelia 777, 1 = Safeth Temple Treasures, 2 = Hedera Neon Matrix
     * @param token EVM address of an allowlisted Hedera HTS fungible token
     * @param activeLines Must be 1, 3, or 5
     * @param betPerLine Wager per line in token smallest units
     * @param clientCommitHash keccak256(abi.encodePacked(clientSecret))
     */
    function commitSpin(
        uint8 gameId,
        address token,
        uint8 activeLines,
        int64 betPerLine,
        bytes32 clientCommitHash
    ) external whenNotPaused nonReentrant returns (uint256 roundId) {
        if (gameId > GAME_HEDERA_NEON) revert InvalidGame();
        if (activeLines != 1 && activeLines != 3 && activeLines != 5) revert InvalidLines();
        if (clientCommitHash == bytes32(0)) revert InvalidRevealSecret();

        TokenConfig memory cfg = tokenConfigs[token];
        if (!cfg.allowed) revert TokenNotAllowed();
        if (
            betPerLine <= 0 ||
            uint64(betPerLine) < cfg.minBetPerLine ||
            uint64(betPerLine) > cfg.maxBetPerLine
        ) {
            revert InvalidBetRange();
        }

        uint256 totalBetU256 = uint256(uint64(betPerLine)) * uint256(activeLines);
        int64 totalBet = _toSafeInt64(totalBetU256);

        // Max potential payout per spin bounded by cfg.maxPayoutCap
        uint256 maxLineMultiplier = _maxMultiplierForGame(gameId);
        uint256 theoreticalMax = uint256(uint64(betPerLine)) * maxLineMultiplier * uint256(activeLines);
        uint256 maxLiabilityU256 = theoreticalMax > cfg.maxPayoutCap ? cfg.maxPayoutCap : theoreticalMax;
        int64 maxLiability = _toSafeInt64(maxLiabilityU256);

        // Allocate 4% of wager to progressive jackpot pool, 96% to houseReserve
        uint256 jackpotAdd = (totalBetU256 * 4) / 100;
        uint256 reserveAdd = totalBetU256 - jackpotAdd;

        // Verify house solvency against post-allocation reserveAdd before accepting wager
        if (houseReserve[token] + reserveAdd < lockedLiability[token] + maxLiabilityU256) {
            revert InsufficientHouseSolvency();
        }

        // Effects: update jackpot, reserve, and locked liability
        jackpotPool[token] += jackpotAdd;
        houseReserve[token] += reserveAdd;
        lockedLiability[token] += maxLiabilityU256;

        roundId = nextRoundId++;
        rounds[roundId] = SpinRound({
            player: msg.sender,
            token: token,
            gameId: gameId,
            activeLines: activeLines,
            betPerLine: betPerLine,
            totalBet: totalBet,
            maxLiability: maxLiability,
            clientCommitHash: clientCommitHash,
            commitBlock: uint64(block.number),
            commitTimestamp: uint64(block.timestamp),
            settled: false
        });

        // Interaction: pull wagered HTS tokens from player
        _safeHtsTransfer(token, msg.sender, address(this), totalBet);

        emit SpinCommitted(roundId, msg.sender, token, gameId, activeLines, totalBet, clientCommitHash);
    }

    /**
     * @notice Step 2: Reveal client secret in a subsequent block and combine with Hedera PRNG (0x169).
     */
    function settleSpin(uint256 roundId, bytes32 clientSecret) external whenNotPaused nonReentrant returns (uint256 payout) {
        SpinRound storage round = rounds[roundId];
        if (round.player == address(0)) revert InvalidAddress();
        if (msg.sender != round.player) revert Unauthorized();
        if (round.settled) revert RoundAlreadySettled();
        if (block.number <= round.commitBlock) revert SameBlockSettlementForbidden();
        if (keccak256(abi.encodePacked(clientSecret)) != round.clientCommitHash) revert InvalidRevealSecret();

        // Mark settled and release locked liability BEFORE external calls (CEI)
        round.settled = true;
        uint256 liability = uint256(uint64(round.maxLiability));
        lockedLiability[round.token] -= liability;

        // Combine Hedera consensus PRNG (0x169) with player secret & immutable round parameters
        bytes32 prngSeed = IPrngSystemContract(PRNG_PRECOMPILE).getPseudorandomSeed();
        bytes32 entropy = keccak256(
            abi.encodePacked(prngSeed, clientSecret, roundId, round.player, round.commitBlock)
        );

        (uint256 basePayout, bool jackpotWon) = _evaluateOutcome(
            entropy,
            round.gameId,
            round.activeLines,
            uint256(uint64(round.betPerLine)),
            tokenConfigs[round.token].maxPayoutCap
        );

        payout = basePayout;
        if (payout > houseReserve[round.token]) {
            payout = houseReserve[round.token];
        }
        if (payout > 0) {
            houseReserve[round.token] -= payout;
        }

        uint256 jackpotReward = 0;
        if (jackpotWon && jackpotPool[round.token] > 0) {
            jackpotReward = jackpotPool[round.token];
            jackpotPool[round.token] = 0;
            payout += jackpotReward;
        }

        if (payout > 0) {
            int64 safePayout = _toSafeInt64(payout);
            _safeHtsTransfer(round.token, address(this), round.player, safePayout);
        }

        emit SpinSettled(roundId, round.player, round.token, round.gameId, payout, jackpotWon, entropy);
    }

    /**
     * @notice Safety hatch: allows a player to reclaim their wager if unsettled after REFUND_TIMEOUT.
     */
    function reclaimExpiredSpin(uint256 roundId) external nonReentrant {
        SpinRound storage round = rounds[roundId];
        if (round.player == address(0)) revert InvalidAddress();
        if (msg.sender != round.player) revert Unauthorized();
        if (round.settled) revert RoundAlreadySettled();
        if (block.timestamp < uint256(round.commitTimestamp) + REFUND_TIMEOUT) {
            revert RefundTimeoutNotReached();
        }

        round.settled = true;
        lockedLiability[round.token] -= uint256(uint64(round.maxLiability));

        uint256 totalBetU256 = uint256(uint64(round.totalBet));
        uint256 jackpotPart = (totalBetU256 * 4) / 100;
        uint256 reservePart = totalBetU256 - jackpotPart;

        if (jackpotPool[round.token] >= jackpotPart) {
            jackpotPool[round.token] -= jackpotPart;
        }
        if (houseReserve[round.token] >= reservePart) {
            houseReserve[round.token] -= reservePart;
        }

        _safeHtsTransfer(round.token, address(this), round.player, round.totalBet);
        emit SpinRefunded(roundId, round.player, round.token, round.totalBet);
    }

    // -------------------------------------------------------------------------
    // Internal Helpers & Paytable Math
    // -------------------------------------------------------------------------
    function _maxMultiplierForGame(uint8 gameId) internal pure returns (uint256) {
        if (gameId == GAME_HEDERA_NEON) return 250;
        if (gameId == GAME_SAFETH_TEMPLE) return 220;
        return 200; // GAME_AURELIA_777
    }

    function _evaluateOutcome(
        bytes32 entropy,
        uint8 gameId,
        uint8 activeLines,
        uint256 betPerLine,
        uint64 maxPayoutCap
    ) internal pure returns (uint256 payout, bool jackpotWon) {
        uint256 roll = uint256(entropy) % 10_000;

        // Grand Jackpot (0.10% base probability on 5 active lines, scaled by activeLines)
        if (roll < uint256(activeLines) * 2) {
            payout = betPerLine * _maxMultiplierForGame(gameId);
            jackpotWon = true;
        } else if (roll < 180) {
            // Big 5-of-a-kind / high symbol surge
            payout = betPerLine * 30;
        } else if (roll < 950) {
            // Medium 4-of-a-kind line hit
            payout = betPerLine * 8;
        } else if (roll < 3100) {
            // Standard 3-of-a-kind line hit
            payout = betPerLine * 2;
        } else {
            payout = 0;
        }

        if (payout > maxPayoutCap) {
            payout = maxPayoutCap;
        }
    }

    function _toSafeInt64(uint256 val) internal pure returns (int64) {
        if (val == 0 || val > uint256(uint64(type(int64).max))) {
            revert Int64BoundsExceeded();
        }
        return int64(uint64(val));
    }

    function _safeHtsTransfer(address token, address from, address to, int64 amount) internal {
        int64 rc = IHederaTokenService(HTS_PRECOMPILE).transferToken(token, from, to, amount);
        if (rc != HEDERA_SUCCESS) {
            revert HtsCallFailed(rc);
        }
    }
}
