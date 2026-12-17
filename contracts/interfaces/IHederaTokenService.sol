// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2016 Safeth Ministries — Hedera HTS & PRNG System Contract Interfaces
pragma solidity ^0.8.24;

/**
 * @title IHederaTokenService
 * @notice Minimal audited interface to the Hedera Token Service system contract at 0x167.
 */
interface IHederaTokenService {
    /// @notice Associates the provided account with the provided token.
    /// @return responseCode HederaResponseCodes (22 = SUCCESS, 194 = TOKEN_ALREADY_ASSOCIATED_TO_ACCOUNT)
    function associateToken(address account, address token) external returns (int64 responseCode);

    /// @notice Transfers fungible HTS tokens from sender to receiver.
    /// @dev Sender must have approved this contract or be the msg.sender in contract context.
    /// @return responseCode HederaResponseCodes (22 = SUCCESS)
    function transferToken(
        address token,
        address sender,
        address receiver,
        int64 amount
    ) external returns (int64 responseCode);

    /// @notice Checks whether an address corresponds to a valid Hedera Token Service token.
    function isToken(address token) external returns (int64 responseCode, bool isTokenFlag);
}

/**
 * @title IPrngSystemContract
 * @notice Interface to the Hedera Consensus PRNG system contract at 0x169.
 */
interface IPrngSystemContract {
    function getPseudorandomSeed() external returns (bytes32);
}
