let cachedAddress = null
let cachedAbi = null

/**
 * 动态从 public/contracts/ 加载合约地址和 ABI
 * 每次调用都重新 fetch，解决 Hardhat 重启后合约地址变化的问题
 */
export async function loadContractConfig() {
  const [addrRes, abiRes] = await Promise.all([
    fetch('/contracts/contract-address.json'),
    fetch('/contracts/CrowdfundingPlatform.json')
  ])

  if (!addrRes.ok || !abiRes.ok) {
    throw new Error('合约配置文件加载失败，请先运行部署脚本')
  }

  const addrData = await addrRes.json()
  const abiData = await abiRes.json()

  return {
    address: addrData.CrowdfundingPlatform,
    abi: abiData.abi
  }
}

/**
 * 获取缓存的合约配置（初始化时调用一次）
 */
export async function getContractConfig() {
  if (!cachedAddress || !cachedAbi) {
    const config = await loadContractConfig()
    cachedAddress = config.address
    cachedAbi = config.abi
  }
  return { address: cachedAddress, abi: cachedAbi }
}

/**
 * 清除缓存，强制下次重新加载（合约重新部署后调用）
 */
export function clearContractCache() {
  cachedAddress = null
  cachedAbi = null
}
