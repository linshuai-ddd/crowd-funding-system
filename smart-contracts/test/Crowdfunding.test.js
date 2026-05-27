const { expect } = require("chai");
const { ethers } = require("hardhat");

// 辅助函数：将天数转换为秒
const daysToSeconds = (days) => days * 24 * 60 * 60;

describe("CrowdfundingPlatform (Ethers v6)", function () {
  let Crowdfunding;
  let crowdfunding;
  let owner, creator, donor1, donor2;

  beforeEach(async function () {
    // 1. 获取测试账户
    [owner, creator, donor1, donor2] = await ethers.getSigners();

    // 2. 获取合约工厂
    Crowdfunding = await ethers.getContractFactory("CrowdfundingPlatform");

    // 3. 部署合约
    crowdfunding = await Crowdfunding.deploy();
    
    // 【关键修改点 1】 v6 版本不再使用 .deployed()，而是使用 .waitForDeployment()
    await crowdfunding.waitForDeployment(); 
  });

  describe("核心业务流程", function () {
    
    it("应该能成功发起一个众筹项目", async function () {
      // 【关键修改点 2】 v6 去掉了 .utils，直接使用 ethers.parseEther
      const goal = ethers.parseEther("10"); 
      
      const provider = ethers.provider;
      const block = await provider.getBlock("latest");
      const startTime = block.timestamp + 60;
      const endTime = startTime + daysToSeconds(7);

      // 发起项目
      await expect(crowdfunding.connect(creator).launch(goal, startTime, endTime))
        .to.emit(crowdfunding, "Launch")
        .withArgs(1, creator.address, goal, startTime, endTime);

      // 验证链上数据
      const campaign = await crowdfunding.campaigns(1);
      expect(campaign.creator).to.equal(creator.address);
      expect(campaign.goal).to.equal(goal);
    });

    it("应该允许用户在活动期间捐款 (Pledge)", async function () {
      const goal = ethers.parseEther("10");
      const provider = ethers.provider;
      const block = await provider.getBlock("latest");
      const startTime = block.timestamp + 60;
      const endTime = startTime + daysToSeconds(7);
      
      await crowdfunding.connect(creator).launch(goal, startTime, endTime);

      // 时间旅行：快进到开始时间后
      await provider.send("evm_increaseTime", [61]); 
      await provider.send("evm_mine");

      const pledgeAmount = ethers.parseEther("1");
      await expect(crowdfunding.connect(donor1).pledge(1, { value: pledgeAmount }))
        .to.emit(crowdfunding, "Pledge")
        .withArgs(1, donor1.address, pledgeAmount);

      const campaign = await crowdfunding.campaigns(1);
      expect(campaign.pledged).to.equal(pledgeAmount);
      
      const userPledged = await crowdfunding.pledgedAmount(1, donor1.address);
      expect(userPledged).to.equal(pledgeAmount);
    });

    it("项目成功：发起人应该能提取资金 (Claim)", async function () {
      const goal = ethers.parseEther("1");
      const provider = ethers.provider;
      const block = await provider.getBlock("latest");
      const startTime = block.timestamp + 100;
      const endTime = startTime + 1000;

      await crowdfunding.connect(creator).launch(goal, startTime, endTime);

      // 快进到开始
      await provider.send("evm_increaseTime", [101]);
      await provider.send("evm_mine");

      // 捐款 2 ETH
      await crowdfunding.connect(donor1).pledge(1, { value: ethers.parseEther("2") });

      // 还没结束时提取应该失败
      await expect(crowdfunding.connect(creator).claim(1)).to.be.revertedWith("Not ended");

      // 快进到结束
      await provider.send("evm_increaseTime", [2000]);
      await provider.send("evm_mine");

      // 记录提取前余额
      const balanceBefore = await provider.getBalance(creator.address);

      // 提取资金
      const tx = await crowdfunding.connect(creator).claim(1);
      const receipt = await tx.wait();
      
      // 【关键修改点 3】 v6 中 BigInt 可以直接进行数学运算 (+ - * /)，不需要 .mul() .add()
      const gasUsed = receipt.gasUsed * receipt.gasPrice;

      // 验证余额
      const balanceAfter = await provider.getBalance(creator.address);
      
      // 逻辑: 初始余额 + 众筹到的 2 ETH - 手续费 == 当前余额
      // 注意：这里全是 BigInt 运算
      expect(balanceAfter).to.equal(balanceBefore + ethers.parseEther("2") - gasUsed);
    });

    it("项目失败：捐赠者应该能退款 (Refund)", async function () {
      const goal = ethers.parseEther("10"); 
      const provider = ethers.provider;
      const block = await provider.getBlock("latest");
      const startTime = block.timestamp + 100;
      const endTime = startTime + 1000;

      await crowdfunding.connect(creator).launch(goal, startTime, endTime);

      await provider.send("evm_increaseTime", [101]);
      await provider.send("evm_mine");

      // 捐款 1 ETH (未达标)
      await crowdfunding.connect(donor1).pledge(1, { value: ethers.parseEther("1") });

      await provider.send("evm_increaseTime", [2000]);
      await provider.send("evm_mine");

      const balanceBefore = await provider.getBalance(donor1.address);

      const tx = await crowdfunding.connect(donor1).refund(1);
      const receipt = await tx.wait();
      const gasUsed = receipt.gasUsed * receipt.gasPrice;

      const balanceAfter = await provider.getBalance(donor1.address);
      
      // 逻辑: 初始余额 + 退回的 1 ETH - 手续费 == 当前余额
      expect(balanceAfter).to.equal(balanceBefore + ethers.parseEther("1") - gasUsed);
    });

  });
});