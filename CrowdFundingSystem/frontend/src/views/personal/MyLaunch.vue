<template>
  <div>
    <div class="panel-title">我的发起</div>

    <div class="list-header">
      <el-row>
        <el-col :span="9">项目信息</el-col>
        <el-col :span="3" class="text-center">目标金额</el-col>
        <el-col :span="3" class="text-center">已筹金额</el-col>
        <el-col :span="3" class="text-center">当前状态</el-col>
        <el-col :span="3" class="text-center">进度</el-col>
        <el-col :span="3" class="text-center">操作</el-col>
      </el-row>
    </div>

    <div v-if="projectList.length === 0" class="empty-box">
      <i class="el-icon-folder-opened"></i>
      <p>暂无发起的项目</p>
    </div>

    <div v-for="item in projectList" :key="item.id" class="project-item">
      <div class="item-meta">
        <span class="date">创建时间：{{ item.createTime | formatDate }}</span>
        <el-popconfirm
            v-if="item.status === 0 || item.status === 3"
            title="确定彻底删除这个项目吗？"
            @confirm="handleDelete(item.id)">
          <i slot="reference" class="el-icon-delete del-btn" title="删除项目"></i>
        </el-popconfirm>
      </div>

      <el-row type="flex" align="middle" class="item-body">
        <el-col :span="9">
          <div class="info-box" @click="$router.push('/project/detail/' + item.id)">
            <img :src="getImage(item.headerImage)" class="thumb">
            <div class="title">{{ item.projectName }}</div>
          </div>
        </el-col>

        <el-col :span="3" class="text-center">
          <span style="color: #666;">{{ item.money }} ETH</span>
        </el-col>

        <el-col :span="3" class="text-center">
          <span style="color: #F56C6C; font-weight: bold;">{{ item.currentAmount || 0 }} ETH</span>
        </el-col>

        <el-col :span="3" class="text-center">
          <el-tag :type="statusType(item.status)" size="small">{{ statusText(item.status) }}</el-tag>
        </el-col>

        <el-col :span="3" class="text-center">
          <el-progress :percentage="calculateProgress(item)" :stroke-width="6" :show-text="false"></el-progress>
          <div style="font-size: 12px; color: #999; margin-top: 5px;">{{ calculateProgress(item) }}%</div>
        </el-col>

        <el-col :span="3" class="text-center">
          <el-button
              v-if="item.status === 0 || item.status === 1"
              type="text"
              size="small"
              style="color: #F56C6C"
              @click="openOfflineDialog(item)"
              :loading="isTakingDown">
            下架项目
          </el-button>

          <el-button type="text" size="small" @click="$router.push('/project/detail/' + item.id)">详情</el-button>
        </el-col>
      </el-row>
    </div>

    <el-dialog title="申请下架项目" :visible.sync="dialogVisible" width="450px">
      <el-alert
          title="下架将唤起钱包在区块链上同步执行，状态将变为'失败'且不可恢复！"
          type="warning"
          :closable="false"
          show-icon
          style="margin-bottom: 20px;">
      </el-alert>

      <el-form label-position="top">
        <el-form-item label="请说明下架理由（必填）">
          <el-input
              type="textarea"
              :rows="4"
              v-model="offlineReason"
              placeholder="例如：筹款目标设定有误、供应链断裂、不再需要资金等...">
          </el-input>
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false" :disabled="isTakingDown">取 消</el-button>
        <el-button type="danger" @click="submitOffline" :loading="isTakingDown">确认下架</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
import Web3 from 'web3';
import { getContractConfig } from '@/utils/contractLoader';

export default {
  data() {
    return {
      user: JSON.parse(localStorage.getItem("user")),
      projectList: [],
      dialogVisible: false,
      offlineReason: '',
      currentProject: null,
      contractAddress: null,
      contractAbi: null,

      // 全局 Loading 锁，防连击
      isTakingDown: false
    }
  },
  async created() {
    await this.loadContract();
    this.loadMyProjects();
  },
  filters: {
    formatDate(val) {
      if(!val) return '';
      return val.replace('T', ' ').substring(0, 16);
    }
  },
  methods: {
    async loadContract() {
      const config = await getContractConfig();
      this.contractAddress = config.address;
      this.contractAbi = config.abi;
    },
    async loadMyProjects() {
      const userStr = localStorage.getItem("user");
      if(!userStr) return this.$router.push('/login');
      const user = JSON.parse(userStr);

      const res = await this.$http.get('/project/list/my', {
        params: { userId: user.id }
      });
      if(res.data.code === 200) {
        this.projectList = res.data.data;
      }
    },

    openOfflineDialog(item) {
      this.currentProject = item;
      this.offlineReason = '';
      this.dialogVisible = true;
    },

    async getWeb3AndContract() {
      if (typeof window.ethereum === 'undefined') {
        this.$message.warning("请安装 MetaMask 插件");
        return null;
      }
      const web3 = new Web3(window.ethereum);
      await window.ethereum.request({ method: 'eth_requestAccounts' });
      const accounts = await web3.eth.getAccounts();

      const contract = new web3.eth.Contract(this.contractAbi, this.contractAddress);
      return { web3, account: accounts[0], contract };
    },

    async submitOffline() {
      if(!this.offlineReason) {
        return this.$message.warning("请填写下架理由");
      }

      try {
        this.isTakingDown = true;

        const ctx = await this.getWeb3AndContract();
        if(!ctx) { this.isTakingDown = false; return; }

        const chainProject = await ctx.contract.methods.campaigns(this.currentProject.id).call();
        const ADMIN_ADDRESS = (await ctx.contract.methods.admin().call()).toLowerCase();
        const isAdmin = ctx.account.toLowerCase() === ADMIN_ADDRESS.toLowerCase();
        const isChainCreator = ctx.account.toLowerCase() === chainProject.creator.toLowerCase();
        const isMySqlOwner = String(this.currentProject.userId) === String(this.user.id);

        if (!isAdmin && !isChainCreator && !isMySqlOwner) {
          this.$message.error("下架中断：您不是该项目的发起人，也不是管理员");
          this.isTakingDown = false;
          return;
        }

        if (isAdmin) {
          this.$message.warning("管理员操作：正在请求区块链执行下架...");
          await ctx.contract.methods.cancelProject(this.currentProject.id).send({
            from: ctx.account, gas: 500000
          });
          this.$message.success("链上下架成功！正在同步数据库...");

          const params = new URLSearchParams();
          params.append('projectId', this.currentProject.id);
          params.append('userId', this.user.id);
          params.append('reason', this.offlineReason);
          await this.$http.post('/project/offline', params);

          this.$message.success("项目下架完成");
          this.dialogVisible = false;
          this.loadMyProjects();
        } else {
          const params = new URLSearchParams();
          params.append('projectId', this.currentProject.id);
          params.append('userId', this.user.id);
          params.append('reason', this.offlineReason);
          const res = await this.$http.post('/project/request-offline', params);
          if (res.data.code === 200) {
            this.$message.success("下架申请已提交，请等待管理员审核");
            this.dialogVisible = false;
            this.loadMyProjects();
          } else {
            this.$message.error(res.data.msg);
          }
        }

      } catch (e) {
        console.error(e);
        let errorMsg = e.message || "未知错误";

        if (errorMsg.includes("Already cancelled")) {
          this.$message.warning("状态异常：该项目在链上已经是下架状态！正在为您刷新最新列表...");
          this.dialogVisible = false;
          this.loadMyProjects();
        } else if (errorMsg.includes("User denied transaction") || errorMsg.includes("rejected")) {
          this.$message.info("您取消了 MetaMask 钱包签名");
        } else if (errorMsg.includes("Not authorized")) {
          this.$message.error("下架中断：您不是该项目的链上发起人");
        } else {
          this.$message.error("下架失败: " + errorMsg);
        }
      } finally {
        // 无论成功还是失败，都释放锁定
        this.isTakingDown = false;
      }
    },

    async handleDelete(id) {
      const res = await this.$http.post('/project/delete?id=' + id);
      if(res.data.code === 200) {
        this.$message.success("删除成功");
        this.loadMyProjects();
      } else {
        this.$message.error(res.data.msg);
      }
    },

    getImage(path) {
      return path ? '/api' + path : '';
    },
    calculateProgress(item) {
      if (!item.money) return 0;
      let p = (item.currentAmount / item.money) * 100;
      return p > 100 ? 100 : Number(p.toFixed(0));
    },
    statusType(s) {
      const map = {0: 'info', 1: 'primary', 2: 'success', 3: 'danger'};
      return map[s];
    },
    statusText(s) {
      const map = {0: '审核中', 1: '众筹中', 2: '众筹成功', 3: '已下架/失败'};
      return map[s] || '未知';
    }
  }
}
</script>

<style scoped>
.panel-title { font-size: 18px; font-weight: bold; margin-bottom: 20px; }
.list-header { background: #f5f7fa; padding: 10px 20px; color: #909399; font-size: 13px; margin-bottom: 20px; }
.text-center { text-align: center; }
.project-item { border: 1px solid #ebeef5; margin-bottom: 20px; transition: all 0.3s; }
.project-item:hover { box-shadow: 0 2px 12px 0 rgba(0,0,0,.1); border-color: #409EFF; }
.item-meta { background: #fdfdfd; padding: 10px 20px; border-bottom: 1px solid #ebeef5; display: flex; justify-content: space-between; color: #999; font-size: 12px; }
.del-btn { cursor: pointer; font-size: 16px; margin-left: 10px; }
.del-btn:hover { color: #F56C6C; }
.item-body { padding: 20px; }
.info-box { display: flex; align-items: center; cursor: pointer; }
.thumb { width: 80px; height: 60px; object-fit: cover; margin-right: 15px; border-radius: 4px; }
.title { font-size: 14px; color: #333; font-weight: bold; }
.title:hover { color: #409EFF; }
.empty-box { text-align: center; padding: 60px; color: #999; }
.empty-box i { font-size: 40px; margin-bottom: 10px; }
</style>