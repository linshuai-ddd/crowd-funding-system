<template>
  <div style="padding: 20px;">
    <h2 style="color: #F56C6C; border-bottom: 3px solid #F56C6C; padding-bottom: 10px; margin-bottom: 20px;">
      <i class="el-icon-s-order"></i> 系统订单管理 (链上 + 链下)
    </h2>

    <el-card shadow="always">
      <div style="margin-bottom: 20px; display: flex; justify-content: space-between;">
        <el-button type="primary" icon="el-icon-refresh" @click="loadData">刷新列表</el-button>
        <el-alert
            title="提示：删除操作将尝试先调用智能合约取消项目(触发退款机制)，再清理本地数据库"
            type="error"
            show-icon
            :closable="false"
            style="width: 70%;">
        </el-alert>
      </div>

      <el-table :data="tableData" border style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>

        <el-table-column label="项目名称" min-width="200">
          <template slot-scope="scope">
            <span v-if="scope.row.projectName">{{ scope.row.projectName }} (ID: {{scope.row.projectId}})</span>
            <el-tag type="danger" v-else>⚠️ 项目已删除 (脏数据)</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="userId" label="买家ID" width="100" align="center"></el-table-column>

        <el-table-column label="金额 (ETH)" width="120" align="center">
          <template slot-scope="scope">
            <span style="color: #F56C6C; font-weight: bold;">{{ scope.row.amount }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="下单时间" width="180" align="center">
          <template slot-scope="scope">{{ scope.row.createTime | formatDate }}</template>
        </el-table-column>

        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template slot-scope="scope">
            <el-button type="danger" size="small" icon="el-icon-delete" @click="confirmDelete(scope.row)">
              删除项目及订单
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="pendingOfflineList.length > 0" shadow="always" v-loading="offlineLoading"
             style="margin-top: 20px;">
      <div slot="header">
        <i class="el-icon-warning" style="color: #E6A23C;"></i>
        <span style="color: #E6A23C; font-weight: bold;">待审核下架申请</span>
      </div>
      <el-table :data="pendingOfflineList" stripe>
        <el-table-column prop="id" label="项目ID" width="80" align="center"></el-table-column>
        <el-table-column prop="projectName" label="项目名称" min-width="180"></el-table-column>
        <el-table-column label="申请理由" min-width="280">
          <template slot-scope="scope">
            {{ (scope.row.auditMsg || '').replace('【下架申请-待审核】理由: ', '') }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template slot-scope="scope">
            <el-button type="success" size="small" @click="approveOffline(scope.row.id, true)">批准</el-button>
            <el-button type="danger" size="small" @click="approveOffline(scope.row.id, false)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
// 1. 引入 Web3
import Web3 from 'web3';
import { getContractConfig } from '@/utils/contractLoader';

export default {
  data() {
    return {
      tableData: [],
      loading: false,
      web3: null,
      contract: null,
      account: null,

      contractAddress: null,
      contractAbi: null,
      pendingOfflineList: [],
      offlineLoading: false
    }
  },
  filters: { formatDate(val) { return val ? val.replace('T', ' ').substring(0, 16) : '' } },
  async created() {
    await this.loadContract();
    await this.initWeb3();
    this.loadData();
    this.loadPendingOffline();
  },
  methods: {
    async loadContract() {
      const config = await getContractConfig();
      this.contractAddress = config.address;
      this.contractAbi = config.abi;
    },
    async initWeb3() {
      if (window.ethereum) {
        this.web3 = new Web3(window.ethereum);
        try {
          const accounts = await window.ethereum.request({ method: 'eth_requestAccounts' });
          this.account = accounts[0];

          // 调试日志：确保地址正确读取
          console.log(">>> 当前合约地址:", this.contractAddress);
          console.log(">>> 当前操作账户:", this.account);

          if (!this.contractAddress || typeof this.contractAddress !== 'string') {
            this.$message.error("合约地址加载失败，请检查 contract-address.json");
            return;
          }

          this.contract = new this.web3.eth.Contract(this.contractAbi, this.contractAddress);
        } catch (error) {
          console.error("Web3 初始化错误:", error);
          this.$message.error("请确保 MetaMask 已连接且网络正确");
        }
      } else {
        this.$message.warning("检测到未安装 MetaMask 插件");
      }
    },

    async loadData() {
      this.loading = true;
      try {
        // 【后端路径修复】使用 /sys/order 防止与普通订单接口冲突
        const res = await this.$http.get('/sys/order/list/all');
        if(res.data.code === 200) {
          this.tableData = res.data.data;
        } else {
          this.$message.error("加载列表失败: " + res.data.msg);
        }
      } catch (e) {
        console.error(e);
        this.$message.error("加载订单列表出错");
      } finally {
        this.loading = false;
      }
    },

    confirmDelete(row) {
      this.$confirm('此操作将尝试在区块链上取消项目(若存在)并清除本地所有关联数据。继续吗?', '警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.handleChainDelete(row);
      }).catch(() => {});
    },

    async handleChainDelete(row) {
      const pid = row.projectId || row.project_id;

      if (pid && this.contract) {
        try {
          this.$message.info("正在请求 MetaMask 签名，取消链上项目...");

          // 【关键修复】手动指定 gas: 500000
          // 如果不加这行，当合约校验失败时，Web3 会估算出一个天文数字导致 "Gas limit 21000000" 报错
          // 加上后，如果失败，MetaMask 会正确提示 "Revert: Not authorized" 等真实原因
          await this.contract.methods.cancelProject(pid).send({
            from: this.account,
            gas: 500000
          });

          this.$message.success("链上项目已取消！正在清理本地数据库...");
        } catch (e) {
          console.error("链上操作异常:", e);
          let errorMsg = "链上操作失败";

          // 智能解析错误原因
          if (e.message) {
            if (e.message.includes("Not authorized")) errorMsg = "权限不足：必须是管理员或发起人";
            else if (e.message.includes("Already cancelled")) errorMsg = "项目此前已取消";
            else if (e.message.includes("Funds already claimed")) errorMsg = "资金已被提走，无法取消";
            else if (e.message.includes("User denied")) errorMsg = "用户拒绝了签名";
          }

          // 如果链上失败（比如已经删过了，或者权限不够），询问是否强制删本地
          const force = await this.$confirm(`${errorMsg}。是否强制删除本地数据？`, '链上错误', {
            confirmButtonText: '强制删除本地',
            cancelButtonText: '取消',
            type: 'error'
          }).catch(()=>false);

          if(!force) return;
        }
      }

      // 无论链上是否成功（只要用户确认），都执行本地清理
      this.callBackendDelete(pid);
    },

    async callBackendDelete(projectId) {
      if (!projectId) return this.$message.error("无法获取项目ID");

      this.loading = true;
      try {
        const res = await this.$http.post('/project/delete?id=' + projectId);
        if (res.data.code === 200) {
          this.$message.success("本地数据清理成功");
          this.loadData();
        } else {
          this.$message.error(res.data.msg);
        }
      } catch (e) {
        this.$message.error("后端删除请求失败");
      } finally {
        this.loading = false;
      }
    },

    async loadPendingOffline() {
      this.offlineLoading = true;
      try {
        const res = await this.$http.get('/project/pending-offline');
        if (res.data.code === 200) {
          this.pendingOfflineList = res.data.data;
        }
      } catch (e) {
        console.error(e);
      } finally {
        this.offlineLoading = false;
      }
    },

    async approveOffline(projectId, approved) {
      const action = approved ? '批准' : '拒绝';
      try {
        await this.$confirm(`确定${action}该下架申请吗？`, '提示', { type: 'warning' });

        if (approved && this.contract) {
          try {
            await this.contract.methods.cancelProject(projectId).send({
              from: this.account, gas: 500000
            });
          } catch (e) {
            if (!e.message.includes('Already cancelled')) throw e;
          }
        }

        const params = new URLSearchParams();
        params.append('projectId', projectId);
        params.append('approved', approved);
        params.append('adminMsg', approved ? '管理员批准下架' : '管理员拒绝下架');

        const res = await this.$http.post('/project/approve-offline', params);
        if (res.data.code === 200) {
          this.$message.success(`${action}成功`);
          this.loadPendingOffline();
          this.loadData();
        } else {
          this.$message.error(res.data.msg);
        }
      } catch (e) {
        if (e !== 'cancel') console.error(e);
      }
    }
  }
}
</script>