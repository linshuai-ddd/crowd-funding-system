const hre = require("hardhat");
const http = require("http");
const fs = require("fs");
const path = require("path");

function apiGet(urlPath) {
  return new Promise((resolve, reject) => {
    http.get(`http://127.0.0.1:9090/api${urlPath}`, (res) => {
      let data = "";
      res.on("data", (chunk) => data += chunk);
      res.on("end", () => {
        try { resolve(JSON.parse(data)); }
        catch (e) { reject(new Error("JSON解析失败")); }
      });
    }).on("error", () => reject(new Error("后端未启动")));
  });
}

function getContractAddress() {
  const p = path.join(__dirname, "../..", "CrowdFundingSystem", "frontend", "public", "contracts", "contract-address.json");
  return JSON.parse(fs.readFileSync(p, "utf8")).CrowdfundingPlatform;
}

async function main() {
  const contractAddress = getContractAddress();
  console.log(`合约地址: ${contractAddress}\n`);

  // ========== 1. 用户 → Signer 映射 ==========
  console.log("=== 1. 用户钱包绑定 ===");
  const signers = await hre.ethers.getSigners();
  const addrMap = {};
  for (const s of signers) addrMap[s.address.toLowerCase()] = s;

  const userRes = await apiGet("/user/list");
  const users = userRes.data;
  const userSigner = {};
  const userIdToAddr = {};

  for (const u of users) {
    if (u.walletAddress && addrMap[u.walletAddress.toLowerCase()]) {
      userSigner[u.id] = addrMap[u.walletAddress.toLowerCase()];
      userIdToAddr[u.id] = u.walletAddress.toLowerCase();
      console.log(`  ${u.username} → ${u.walletAddress} ✓`);
    } else {
      userSigner[u.id] = signers[0];
      userIdToAddr[u.id] = signers[0].address.toLowerCase();
      console.log(`  ${u.username} → 回退Account #0`);
    }
  }
  const adminUser = users.find(u => u.role === 'admin');
  const adminSigner = adminUser ? userSigner[adminUser.id] : signers[0];

  // ========== 2. 创建 Campaign ==========
  console.log("\n=== 2. 重建项目 ===");
  const projRes = await apiGet("/project/list/all");
  const projects = projRes.data.sort((a, b) => a.id - b.id);
  const Crowdfunding = await hre.ethers.getContractFactory("CrowdfundingPlatform");
  const contract = Crowdfunding.attach(contractAddress);

  // startAt 设到未来 5 分钟，给所有交易留足时间
  const baseStart = Math.floor(Date.now() / 1000) + 300;

  for (const p of projects) {
    const id = Number(p.id);
    const existing = await contract.campaigns(id);
    if (existing.endAt > 0) {
      console.log(`  #${id} ${p.projectName} → 已存在`);
      continue;
    }
    const signer = userSigner[p.userId] || signers[0];
    const goalWei = hre.ethers.parseEther(String(p.money || 1));
    const day = Number(p.day || 30);
    const tx = await contract.connect(signer).launch(goalWei, baseStart, baseStart + day * 86400);
    await tx.wait();
    console.log(`  #${id} ${p.projectName} → ${signer.address} (${p.money} ETH)`);
  }

  // ========== 3. 快进时间 ==========
  console.log("\n=== 3. 快进到项目开始时间 ===");
  await hre.ethers.provider.send("evm_increaseTime", [301]);
  await hre.ethers.provider.send("evm_mine", []);
  console.log("  时间已快进 301 秒，项目已开始");

  // ========== 4. 重建支持记录 ==========
  console.log("\n=== 4. 重建支持记录 ===");
  let orders = [];
  try { const r1 = await apiGet("/order/list/all"); if (r1.data) orders = orders.concat(r1.data); } catch (e) {}
  try { const r2 = await apiGet("/sys/order/list/all"); if (r2.data) orders = orders.concat(r2.data); } catch (e) {}

  // 合并：同用户同项目金额累加
  const pledgeMap = {};
  for (const o of orders) {
    if (!o.projectId || !o.userId) continue;
    const key = `${o.projectId}_${o.userId}`;
    pledgeMap[key] = (pledgeMap[key] || 0) + Number(o.amount || 0);
  }

  let pledgeCount = 0;
  for (const [key, amount] of Object.entries(pledgeMap)) {
    const [projectId, userId] = key.split("_").map(Number);
    const signer = userSigner[userId] || signers[0];

    // 创建者不能自筹
    const project = projects.find(p => Number(p.id) === projectId);
    if (project && Number(project.userId) === userId) continue;

    const existing = await contract.pledgedAmount(projectId, signer.address);
    if (existing > 0) {
      console.log(`  #${projectId} u${userId} → 已有 ${hre.ethers.formatEther(existing)} ETH`);
      continue;
    }

    try {
      const wei = hre.ethers.parseEther(amount.toFixed(4));
      const tx = await contract.connect(signer).pledge(projectId, { value: wei, gas: 500000 });
      await tx.wait();
      pledgeCount++;
      console.log(`  #${projectId} u${userId} → ${amount} ETH ✓`);
    } catch (e) {
      console.error(`  #${projectId} u${userId} → 失败: ${e.reason || e.message}`);
    }
  }
  console.log(`  共重建 ${pledgeCount} 条`);

  // ========== 5. 恢复状态 ==========
  console.log("\n=== 5. 恢复项目状态 ===");
  for (const p of projects) {
    const id = Number(p.id);
    const campaign = await contract.campaigns(id);

    if (p.status === 3 && !campaign.cancelled) {
      try {
        await (await contract.connect(adminSigner).cancelProject(id, { gas: 500000 })).wait();
        console.log(`  #${id} ${p.projectName} → 已取消 ✓`);
      } catch (e) {
        console.error(`  #${id} → 取消失败: ${e.reason || e.message}`);
      }
    } else if (p.status === 2 && !campaign.claimed) {
      const creatorSigner = userSigner[Number(p.userId)] || signers[0];
      if (campaign.pledged >= campaign.goal) {
        try {
          await (await contract.connect(creatorSigner).claim(id, { gas: 500000 })).wait();
          console.log(`  #${id} ${p.projectName} → 已提款 ✓`);
        } catch (e) {
          console.error(`  #${id} → 提款失败: ${e.reason || e.message}`);
        }
      } else {
        console.log(`  #${id} ${p.projectName} → 未达标，跳过提款 (${hre.ethers.formatEther(campaign.pledged)}/${hre.ethers.formatEther(campaign.goal)})`);
      }
    }
  }

  console.log(`\n========================================`);
  console.log(`链上项目: ${Number(await contract.count())} | MySQL: ${projects.length}`);
  console.log(`管理员: ${await contract.admin()}`);
  console.log(`全部完成！`);
}

main().then(() => process.exit(0)).catch(e => { console.error(e); process.exit(1); });
