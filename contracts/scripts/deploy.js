const hre = require("hardhat");

async function main() {
  const signers = await hre.ethers.getSigners();
  if (!signers.length) {
    throw new Error(
      "Missing deployer key. Set HEDERA_TESTNET_PRIVATE_KEY in contracts/.env before deploying."
    );
  }

  const deployer = signers[0];
  const balance = await hre.ethers.provider.getBalance(deployer.address);
  console.log(`Deploying AureliaSlotsVault to ${hre.network.name} from ${deployer.address}`);
  console.log(`Deployer balance: ${hre.ethers.formatEther(balance)} HBAR`);

  if (balance === 0n) {
    throw new Error("Deployer account has 0 HBAR. Fund it at https://portal.hedera.com/ first.");
  }

  const VaultFactory = await hre.ethers.getContractFactory("AureliaSlotsVault");
  const vault = await VaultFactory.deploy();
  await vault.waitForDeployment();

  const deployedAddress = await vault.getAddress();
  const explorerBase =
    hre.network.name === "hederaMainnet"
      ? "https://hashscan.io/mainnet/contract"
      : "https://hashscan.io/testnet/contract";

  console.log(`AureliaSlotsVault deployed at: ${deployedAddress}`);
  console.log(`HashScan Explorer: ${explorerBase}/${deployedAddress}`);
  console.log(
    "Next step: Copy this contract EVM address into HEDERA_VAULT_CONTRACT_ADDRESS in AI Studio Secrets."
  );
}

main().catch((err) => {
  console.error(err);
  process.exitCode = 1;
});
