require("dotenv").config();
require("@nomicfoundation/hardhat-toolbox");

const testnetKey = process.env.HEDERA_TESTNET_PRIVATE_KEY?.trim();
const mainnetKey = process.env.HEDERA_MAINNET_PRIVATE_KEY?.trim();

/** @type import('hardhat/config').HardhatUserConfig */
module.exports = {
  solidity: {
    version: "0.8.24",
    settings: {
      optimizer: {
        enabled: true,
        runs: 200,
      },
    },
  },
  paths: {
    sources: ".",
    tests: "./test",
    cache: "./cache",
    artifacts: "./artifacts",
  },
  networks: {
    hederaTestnet: {
      url: "https://testnet.hashio.io/api",
      chainId: 296,
      accounts: testnetKey ? [testnetKey] : [],
    },
    hederaMainnet: {
      url: "https://mainnet.hashio.io/api",
      chainId: 295,
      accounts: mainnetKey ? [mainnetKey] : [],
    },
  },
};
