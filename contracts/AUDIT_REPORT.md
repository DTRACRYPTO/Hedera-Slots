# Security Audit Report — Aurelia Slots (`© 2016 Safeth Ministries`)

## Scope
- `contracts/AureliaSlotsVault.sol`
- `contracts/interfaces/IHederaTokenService.sol`
- `app/src/main/java/com/example/hedera/*`
- `app/src/main/AndroidManifest.xml`

## Verified Controls
1. **Hedera HTS Precompile (`0x167`) Safety**:
   - Strict `int64` range enforcement (`_toSafeInt64`) prevents silent wrap-around when bridging EVM `uint256` math to Hedera HTS `int64` transfers.
   - All `isToken`, `associateToken`, and `transferToken` calls assert `HederaResponseCodes.SUCCESS` (`22`) or `TOKEN_ALREADY_ASSOCIATED_TO_ACCOUNT` (`194`).
2. **Provably Fair Commit-Reveal + Hedera PRNG (`0x169`)**:
   - Uses `IPrngSystemContract(0x169).getPseudorandomSeed()` combined with a player-committed Keccak-256 secret across distinct blocks (`block.number > commitBlock`).
   - Android `HederaWalletBridge` uses `java.security.SecureRandom` and pure-Kotlin `Keccak256` so client commitments and ABI selectors match Solidity `keccak256` byte-for-byte.
3. **Solvency, Reentrancy, & Recovery**:
   - `commitSpin` checks post-allocation `houseReserve[token] + reserveAdd >= lockedLiability[token] + maxLiability`.
   - `withdrawReserve` explicitly prevents withdrawing any `lockedLiability`.
   - `nonReentrant` mutex + Checks-Effects-Interactions protects all token transfers.
   - `reclaimExpiredSpin` guarantees players can recover escrowed HTS tokens after `1 hours` if a round is never settled.
4. **Wallet & Mirror Node Hardening (HashPack & Champagne Wallet)**:
   - WalletConnect v2 pairing URIs use `SecureRandom` topics/keys and Android `Intent.ACTION_VIEW` deep links (`hashpack://wc?uri=`, `https://link.hashpack.app/wc?uri=`, `champagne://wc?uri=`, `wc:`).
   - All Hedera Account and HTS Token IDs pass strict `^0\.0\.[1-9][0-9]{0,10}$` validation before Mirror Node HTTPS queries (`usesCleartextTraffic="false"`, `allowBackup="false"`).
