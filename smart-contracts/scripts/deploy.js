const hre = require("hardhat");
const fs = require("fs");
const path = require("path");

async function main() {
  console.log("🚀 开始部署合约...");

  // 1. 获取合约工厂
  // 确保这里的名字 "CrowdfundingPlatform" 与你 Solidity 文件中的 contract 名字一致
  const Crowdfunding = await hre.ethers.getContractFactory("CrowdfundingPlatform");

  // 2. 发起部署交易
  const crowdfunding = await Crowdfunding.deploy();

  // 3. 等待部署完成 (Hardhat + Ethers v6 写法)
  await crowdfunding.waitForDeployment();

  // 4. 获取合约地址 (Hardhat + Ethers v6 写法)
  const contractAddress = crowdfunding.target;

  console.log("✅ 众筹合约部署成功！");
  console.log("📍 合约地址:", contractAddress);

  // 5. 自动导出地址和 ABI 到前端目录
  await saveFrontendFiles(crowdfunding, contractAddress);
}

/**
 * 将合约地址和 ABI 保存到前端目录，方便 Vue 直接调用
 */
async function saveFrontendFiles(contract, address) {
  // =================================================================
  // 【请根据你的实际项目结构修改这里的路径】
  // 假设结构为：
  // my-project/
  //   ├── blockchain/ (当前 hardhat 项目)
  //   └── frontend/   (你的 vue 项目)
  // 那么路径就是 ../../frontend/src/assets/contracts
  // =================================================================
  const outputDir = path.join(__dirname, "../../frontend/src/assets/contracts");

  // 如果你想保存在当前目录下测试，可以使用下面这行：
  // const outputDir = path.join(__dirname, "../frontend-output");

  // 1. 确保目录存在
  if (!fs.existsSync(outputDir)) {
    fs.mkdirSync(outputDir, { recursive: true });
    console.log("📂 创建前端目录:", outputDir);
  }

  // 2. 保存合约地址 (contract-address.json)
  fs.writeFileSync(
    path.join(outputDir, "contract-address.json"),
    JSON.stringify({ CrowdfundingPlatform: address }, undefined, 2)
  );

  // 3. 保存合约 ABI (CrowdfundingPlatform.json)
  // 使用 hre.artifacts 读取编译后的元数据
  const Artifact = await hre.artifacts.readArtifact("CrowdfundingPlatform");

  fs.writeFileSync(
    path.join(outputDir, "CrowdfundingPlatform.json"),
    JSON.stringify(Artifact, undefined, 2)
  );

  console.log("💾 成功导出 ABI 和地址到:", outputDir);
}

// 执行脚本
main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });