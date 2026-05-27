require("@nomicfoundation/hardhat-toolbox");
require("dotenv").config();

/**
 * @type import('hardhat/config').HardhatUserConfig
 */
module.exports = {
  // 1. Solidity 编译器配置
  solidity: {
    version: "0.8.19",
    settings: {
      optimizer: {
        enabled: true,
        runs: 200 // 优化 Gas
      }
    }
  },

  // 2. 网络配置 (关键修改)
  networks: {
    // 内置网络
    hardhat: {
      chainId: 1337
    },
    // 【重点】连接 Ganache 本地持久化节点
    localhost: {
      url: "http://127.0.0.1:8545", // Ganache 默认端口
      chainId: 1337,                 // 【新增】Ganache 默认 Chain ID 是 1337 (必须加这个)
      // accounts: [...]             // 如果部署报错说没账号，这里才需要填私钥，通常 Ganache 会自动管理
    },
  },

  // 3. 路径配置
  paths: {
    sources: "./contracts",
    tests: "./test",
    cache: "./cache",
    // artifacts: "./artifacts"      // 默认路径
    // 【建议】如果你想让前端直接读取 ABI，可以把路径改成前端目录 (可选)
    // artifacts: "./frontend/src/artifacts"
  }
};