# Aurelia Slots — Hedera Smart Contracts (`© 2016 Safeth Ministries`)

## Overview
`AureliaSlotsVault.sol` runs multi-game slots on the **Hedera Smart Contract Service (HSCS)** using **any allowlisted Hedera Token Service (HTS) fungible token**.

### Contracts
- `AureliaSlotsVault.sol`: Main slot vault supporting 3 slot games (`0`: Aurelia Monte Carlo 777, `1`: Safeth Temple Treasures, `2`: Hedera Neon Matrix), multi-token HTS escrow & payout, progressive jackpot pool, and solvency-checked reserves.
- `interfaces/IHederaTokenService.sol`: Interfaces for the Hedera Token Service precompile (`0x167`) and Hedera PRNG system contract (`0x169`).

---

## Launching on Hedera Testnet (2 Ways)

### Option A: Hardhat + Hashio JSON-RPC (`contracts/`)
1. Create a free funded Testnet ECDSA account at [Hedera Developer Portal](https://portal.hedera.com/) (or export your Testnet ECDSA key from HashPack).
2. In `contracts/`:
   ```bash
   cp .env.example .env
   # Set HEDERA_TESTNET_PRIVATE_KEY=0x...
   npm install
   npm run deploy:testnet
   ```
3. Copy the printed contract address (`0x...`) into `HEDERA_VAULT_CONTRACT_ADDRESS` in AI Studio **Secrets**.

### Option B: Browser Deployment with Remix + HashPack / MetaMask
1. Open [Remix IDE](https://remix.ethereum.org/) and import `AureliaSlotsVault.sol` + `interfaces/IHederaTokenService.sol`.
2. Compile with Solidity `0.8.24` (Optimizer enabled, `200` runs).
3. Connect your wallet to **Hedera Testnet** (`RPC: https://testnet.hashio.io/api`, `Chain ID: 296`, `Currency: HBAR`).
4. Click **Deploy** (no constructor arguments), then copy the deployed `0x...` address into `HEDERA_VAULT_CONTRACT_ADDRESS` in AI Studio **Secrets**.

### Post-Deploy Setup (Required Before First On-Chain Spin)
1. Call `configureToken(tokenEvmAddress, true, minBet, maxBet, maxPayoutCap)` as owner to associate the vault with any HTS token (`0.0.x` converted to 20-byte EVM address).
2. Deposit house liquidity with `depositReserve(tokenEvmAddress, amount)`.
