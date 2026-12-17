# Aurelia Slots — Hedera Smart Contracts (`© 2016 Safeth Ministries`)

## Overview
`AureliaSlotsVault.sol` runs multi-game slots on the **Hedera Smart Contract Service (HSCS)** using **any allowlisted Hedera Token Service (HTS) fungible token**.

### Contracts
- `AureliaSlotsVault.sol`: Main slot vault supporting 3 slot games (`0`: Aurelia Monte Carlo 777, `1`: Safeth Temple Treasures, `2`: Hedera Neon Matrix), multi-token HTS escrow & payout, progressive jackpot pool, and solvency-checked reserves.
- `interfaces/IHederaTokenService.sol`: Interfaces for the Hedera Token Service precompile (`0x167`) and Hedera PRNG system contract (`0x169`).

### Security Controls
1. **Hedera Consensus PRNG + Commit-Reveal**: Combines `IPrngSystemContract(0x169).getPseudorandomSeed()` with a player's committed secret hash across separate blocks (`block.number > commitBlock`), preventing miner/validator outcome cherry-picking or frontrunning.
2. **Strict HTS `int64` Bounds Checking**: Validates `amount <= type(int64).max` before casting for HTS `transferToken`, and asserts Hedera response code `22` (`SUCCESS`).
3. **Solvency Reserve Accounting**: Tracks `lockedLiability[token]` per open round; `commitSpin` rejects wagers if `houseReserve` cannot cover `maxLiability`, and `withdrawReserve` prevents withdrawing locked liability.
4. **Checks-Effects-Interactions + Reentrancy Guard**: State updates and liability releases precede every external HTS call.
5. **Two-Step Ownership + Circuit Breaker + Timeout Refund**: Uses `transferOwnership` / `acceptOwnership`, `pause()` / `unpause()`, and `reclaimExpiredSpin` after `1 hours` so player funds are never trapped.

### Deployment (Hedera Testnet / Mainnet)
1. Compile `AureliaSlotsVault.sol` with Solidity `^0.8.24` (via Hardhat/Foundry + Hedera JSON-RPC Relay).
2. Deploy `AureliaSlotsVault` (zero constructor arguments).
3. Call `configureToken(tokenEvmAddress, true, minBet, maxBet, maxPayoutCap)` to associate the vault with any HTS token (`0.0.x` converted to 20-byte EVM address).
4. Deposit house liquidity with `depositReserve(tokenEvmAddress, amount)`.
5. Add the deployed vault EVM address to `HEDERA_VAULT_CONTRACT_ADDRESS` in AI Studio Secrets (or `.env`) and your WalletConnect Cloud Project ID to `WALLETCONNECT_PROJECT_ID`.
