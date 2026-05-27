<template>
  <div class="detail-container">

    <el-page-header
        @back="$router.push('/')"
        content="项目详情"
        title="返回首页"
        style="margin-bottom: 20px;">
    </el-page-header>

    <div v-if="project" class="content-wrapper">

      <div class="header-section">
        <div style="display: flex; justify-content: space-between; align-items: flex-start;">
          <h1>{{ project.projectName }}</h1>

          <div class="action-icons">
            <div class="icon-btn" @click="toggleLike">
              <svg v-if="isLiked" t="1" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="1" width="28" height="28"><path d="M923 283.6c-13.4-31.1-32.6-58.9-56.9-82.8-24.3-23.8-52.5-42.4-84-55.5-32.5-13.5-66.9-20.3-102.4-20.3-49.3 0-97.4 13.5-139.2 39-10 6.1-19.5 12.8-28.5 20.1-9-7.3-18.5-14-28.5-20.1-41.8-25.5-89.9-39-139.2-39-35.5 0-69.9 6.8-102.4 20.3-31.4 13-59.7 31.7-84 55.5-24.4 23.9-43.5 51.7-56.9 82.8-13.9 32.3-21 66.6-21 101.9 0 33.3 6.8 68 20.3 103.3 11.3 29.5 27.5 60.1 48.2 91 32.8 48.9 77.9 99.9 133.9 151.6 92.8 85.7 184.7 144.9 188.6 147.3l23.7 15.2c10.5 6.7 24 6.7 34.5 0l23.7-15.2c3.9-2.5 95.7-61.6 188.6-147.3 56-51.7 101.1-102.7 133.9-151.6 20.7-30.9 37-61.5 48.2-91 13.5-35.3 20.3-70 20.3-103.3 0.1-35.3-7-69.6-20.9-101.9z" p-id="2" fill="#F56C6C"></path></svg>
              <svg v-else t="1" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="3" width="28" height="28"><path d="M923 283.6c-13.4-31.1-32.6-58.9-56.9-82.8-24.3-23.8-52.5-42.4-84-55.5-32.5-13.5-66.9-20.3-102.4-20.3-49.3 0-97.4 13.5-139.2 39-10 6.1-19.5 12.8-28.5 20.1-9-7.3-18.5-14-28.5-20.1-41.8-25.5-89.9-39-139.2-39-35.5 0-69.9 6.8-102.4 20.3-31.4 13-59.7 31.7-84 55.5-24.4 23.9-43.5 51.7-56.9 82.8-13.9 32.3-21 66.6-21 101.9 0 33.3 6.8 68 20.3 103.3 11.3 29.5 27.5 60.1 48.2 91 32.8 48.9 77.9 99.9 133.9 151.6 92.8 85.7 184.7 144.9 188.6 147.3l23.7 15.2c10.5 6.7 24 6.7 34.5 0l23.7-15.2c3.9-2.5 95.7-61.6 188.6-147.3 56-51.7 101.1-102.7 133.9-151.6 20.7-30.9 37-61.5 48.2-91 13.5-35.3 20.3-70 20.3-103.3 0.1-35.3-7-69.6-20.9-101.9z" p-id="4" fill="#909399" fill-opacity="0.3"></path></svg>
              <span>{{ likeCount > 0 ? likeCount : '点赞' }}</span>
            </div>

            <div class="icon-btn" @click="toggleFavorite" style="margin-left: 20px;">
              <i :class="isFavorited ? 'el-icon-star-on' : 'el-icon-star-off'" :style="{color: isFavorited ? '#E6A23C' : '#909399', fontSize: '28px'}"></i>
              <span>{{ isFavorited ? '已收藏' : '收藏' }}</span>
            </div>

            <div class="icon-btn" @click="openShareDialog" style="margin-left: 20px;">
              <i class="el-icon-share" style="color: #909399; font-size: 28px;"></i>
              <span>分享</span>
            </div>
          </div>
        </div>

        <div class="subtitle">
          <el-tag size="small" :type="statusType(project.status)">{{ statusText(project.status) }}</el-tag>
          <el-tag size="small" type="info" style="margin-left: 10px">{{ project.projectCategory || '其他' }}</el-tag>
          <span style="margin-left: 20px; color: #409EFF; cursor: pointer" @click="$router.push('/user/' + project.userId)">
            发起人: {{ project.realName || '匿名' }}
          </span>
        </div>
      </div>

      <el-row :gutter="40" style="margin-top: 30px;">
        <el-col :span="16">
          <img :src="getImage(project.headerImage)" class="main-image">

          <el-card class="desc-card" shadow="never">
            <div slot="header">
              <span style="font-weight: bold; border-left: 4px solid #409EFF; padding-left: 10px;">项目故事</span>
            </div>

            <div class="story-content">
              <div class="desc-text intro">{{ project.projectDescription }}</div>
              <el-divider></el-divider>
              <div v-for="(block, index) in detailsList" :key="index" class="detail-block">
                <p v-if="block.type === 'text'" class="detail-text">{{ block.value }}</p>
                <img v-if="block.type === 'image'" :src="getImage(block.value)" class="detail-img">
              </div>
            </div>
          </el-card>

          <el-card shadow="never" style="margin-top: 30px;">
            <div slot="header" class="clearfix">
              <span style="font-weight: bold">项目讨论</span>
            </div>

            <div style="display: flex; gap: 10px; margin-bottom: 20px;">
              <el-input v-model="commentContent" placeholder="对项目有什么疑问？发条评论吧..." @keyup.enter.native="submitComment"></el-input>
              <el-button type="primary" @click="submitComment">发送</el-button>
            </div>

            <div v-if="commentList.length === 0" style="color:#999; text-align:center; padding:20px;">暂无评论，快来抢沙发</div>
            <div v-else v-for="c in commentList" :key="c.id" style="border-bottom: 1px solid #eee; padding: 15px 0;">
              <div style="display: flex; justify-content: space-between;">
                <div style="display: flex; align-items: center;">
                  <el-avatar :size="30" :src="getImage(c.avatar)" icon="el-icon-user-solid" style="margin-right: 10px; cursor: pointer" @click.native="$router.push('/user/' + c.userId)"></el-avatar>
                  <span style="font-weight: bold; font-size: 14px; margin-right: 10px; cursor: pointer" @click="$router.push('/user/' + c.userId)">{{ c.username }}</span>
                  <span style="font-size: 12px; color: #999;">{{ c.createTime | formatDate }}</span>
                </div>
                <el-button type="text" size="mini" @click="handleFollow(c.userId)">关注TA</el-button>
              </div>
              <div style="margin-top: 10px; padding-left: 40px; color: #333;">{{ c.content }}</div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card shadow="never" class="admin-card" style="margin-bottom: 20px;" v-if="project.status > 0">
            <div slot="header" class="clearfix">
              <span style="font-weight: bold; color: #E6A23C">🔗 区块链资金结算</span>
            </div>

            <div v-if="isCreator">
              <p class="tips">我是发起人：若项目成功且时间结束，可提取资金。</p>
              <el-button
                  type="success"
                  style="width: 100%"
                  @click="handleClaim"
                  :loading="loading"
                  :disabled="project.currentAmount < project.money">
                💰 发起人提款 (Claim)
              </el-button>
              <div v-if="project.currentAmount < project.money" style="margin-top: 8px; color: #F56C6C; font-size: 12px; text-align: center;">
                <i class="el-icon-warning-outline"></i> 尚未达到目标金额，无法提款
              </div>
            </div>

            <div v-else>
              <p class="tips">我是支持者：若项目失败(或被取消)且时间结束，可申请退款。</p>
              <el-button type="warning" style="width: 100%" @click="handleRefund" :loading="loading">
                💸 申请退款 (Refund)
              </el-button>
            </div>
          </el-card>

          <el-card shadow="hover" style="margin-bottom: 20px;">
            <div class="data-item">
              <div class="num">{{ project.currentAmount || 0 }} ETH</div>
              <div class="label">已筹金额</div>
            </div>
            <div class="progress-bar">
              <el-progress :percentage="calculateProgress(project)" :stroke-width="10"></el-progress>
            </div>
            <div class="data-row">
              <span>目标金额：{{ project.money }} ETH</span>
              <span>{{ project.supportCount }} 人支持</span>
            </div>
            <div class="data-row">
              <span>剩余天数：{{ project.day }} 天</span>
            </div>
          </el-card>

          <div class="return-list">
            <h3>选择回报</h3>
            <div v-for="ret in project.returnList" :key="ret.id" class="return-card">
              <div class="return-title">{{ ret.title || '支持档位' }}</div>
              <div class="price">支持 {{ ret.supportMoney }} ETH</div>
              <div class="content">{{ ret.content }}</div>
              <div class="meta">
                <span>运费: {{ ret.freight === 0 ? '包邮' : '¥'+ret.freight }}</span>
                <span>限额: {{ ret.count === 0 ? '不限' : ret.count }}</span>
              </div>
              <div class="meta" style="margin-top: 5px;">
                <span>发货: 项目结束后 {{ ret.returnDays }} 天</span>
              </div>

              <div style="margin-top: 15px;">
                <el-tooltip v-if="isCreator" content="不能支持自己的项目" placement="top">
                  <el-button type="info" disabled style="width: 100%;">无法购买 (我是发起人)</el-button>
                </el-tooltip>
                <el-button v-else type="primary" style="width: 100%;" @click="handleSupport(ret)" :loading="loading">
                  立即支持
                </el-button>
              </div>

            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-dialog title="分享给好友" :visible.sync="shareDialogVisible" width="400px">
      <div v-loading="shareLoading">
        <el-checkbox-group v-model="selectedFriends">
          <div v-for="friend in friendList" :key="friend.id" style="margin-bottom: 15px;">
            <el-checkbox :label="friend.id">
              <div style="display: inline-flex; align-items: center;">
                <el-avatar size="small" :src="getImage(friend.avatar)" icon="el-icon-user-solid" style="margin-right: 10px;"></el-avatar>
                <span style="font-size: 15px;">{{ friend.username }}</span>
              </div>
            </el-checkbox>
          </div>
        </el-checkbox-group>
        <div v-if="friendList.length === 0 && !shareLoading" style="text-align: center; color: #999; padding: 20px 0;">
          您还没有关注任何好友，快去社交中心看看吧~
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="shareDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitShare" :disabled="selectedFriends.length === 0" :loading="shareLoading">发送分享</el-button>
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
      project: null,
      loading: false,
      detailsList: [],
      contractAddress: null,
      contractAbi: null,
      // 评论等
      commentContent: '',
      commentList: [],
      isLiked: false,
      likeCount: 0,
      isFavorited: false,
      favoriteCount: 0,

      // 【新增】分享相关数据
      shareDialogVisible: false,
      shareLoading: false,
      friendList: [],
      selectedFriends: []
    }
  },
  computed: {
    isCreator() {
      const userStr = localStorage.getItem("user");
      if (!userStr || !this.project) return false;
      const user = JSON.parse(userStr);
      return String(user.id) === String(this.project.userId);
    }
  },
  filters: {
    formatDate(val) { return val ? val.replace('T', ' ').substring(0, 16) : ''; }
  },
  created() {
    this.loadContract();
    this.loadDetail(this.$route.params.id);
    this.loadComments();
    this.checkRelation();
  },
  methods: {
    async loadContract() {
      const config = await getContractConfig();
      this.contractAddress = config.address;
      this.contractAbi = config.abi;
    },
    // --- 加载数据 ---
    async loadDetail(id) {
      const res = await this.$http.get('/project/detail/' + id);
      if(res.data.code === 200) {
        this.project = res.data.data;
        if (this.project.projectDetailsJson) {
          try { this.detailsList = JSON.parse(this.project.projectDetailsJson); }
          catch (e) { this.detailsList = []; }
        }
      }
    },
    async checkRelation() {
      const userStr = localStorage.getItem("user");
      if(!userStr) return;
      const user = JSON.parse(userStr);
      const res = await this.$http.get(`/project/relation?userId=${user.id}&projectId=${this.$route.params.id}`);
      if(res.data.code === 200) {
        this.isLiked = res.data.data.isLiked;
        this.isFavorited = res.data.data.isFavorited;
      }
    },

    // --- 【新增】分享逻辑 ---
    openShareDialog() {
      const userStr = localStorage.getItem("user");
      if(!userStr) return this.$message.warning("请先登录后分享");
      this.shareDialogVisible = true;
      this.selectedFriends = [];
      this.fetchFriendList();
    },
    async fetchFriendList() {
      this.shareLoading = true;
      const user = JSON.parse(localStorage.getItem("user"));
      try {
        // 调用我们已经有的获取关注列表接口作为好友列表
        const res = await this.$http.get('/social/follows?userId=' + user.id);
        if(res.data.code === 200) {
          this.friendList = res.data.data;
        }
      } catch (e) {
        console.error(e);
      } finally {
        this.shareLoading = false;
      }
    },
    async submitShare() {
      this.shareLoading = true;
      const user = JSON.parse(localStorage.getItem("user"));
      const payload = {
        senderId: user.id,
        projectId: this.project.id,
        receiverIds: this.selectedFriends,
        content: `快来看看这个很棒的众筹项目吧：【${this.project.projectName}】`
      };

      try {
        const res = await this.$http.post('/social/share', payload);
        if(res.data.code === 200) {
          this.$message.success("分享成功，好友可在消息中查看！");
          this.shareDialogVisible = false;
        } else {
          this.$message.error(res.data.msg);
        }
      } catch (e) {
        console.error(e);
        this.$message.error("分享请求失败");
      } finally {
        this.shareLoading = false;
      }
    },

    // --- 社交互动 ---
    async toggleLike() {
      const user = JSON.parse(localStorage.getItem("user") || '{}');
      if(!user.id) return this.$message.warning("请先登录");
      const res = await this.$http.post(`/project/like?userId=${user.id}&projectId=${this.project.id}`);
      if(res.data.code === 200) {
        this.isLiked = !this.isLiked;
        this.likeCount += (this.isLiked ? 1 : -1);
        if(this.likeCount < 0) this.likeCount = 0;
        this.$message.success(this.isLiked ? "点赞成功" : "取消点赞");
      }
    },
    async toggleFavorite() {
      const user = JSON.parse(localStorage.getItem("user") || '{}');
      if(!user.id) return this.$message.warning("请先登录");
      const res = await this.$http.post(`/project/favorite?userId=${user.id}&projectId=${this.project.id}`);
      if(res.data.code === 200) {
        this.isFavorited = !this.isFavorited;
        this.$message.success(this.isFavorited ? "收藏成功" : "取消收藏");
      }
    },
    async loadComments() {
      const res = await this.$http.get('/comment/list/' + this.$route.params.id);
      if(res.data.code === 200) this.commentList = res.data.data;
    },
    async submitComment() {
      const user = JSON.parse(localStorage.getItem("user") || '{}');
      if(!user.id) return this.$message.warning("请先登录");
      if(!this.commentContent) return this.$message.warning("请输入内容");
      await this.$http.post('/comment/add', {
        projectId: this.project.id, userId: user.id, username: user.username, content: this.commentContent
      });
      this.commentContent = '';
      this.$message.success("评论成功");
      this.loadComments();
    },
    async handleFollow(targetId) {
      const user = JSON.parse(localStorage.getItem("user") || '{}');
      if(!user.id) return this.$message.warning("请先登录");
      if(String(user.id) === String(targetId)) return this.$message.warning("不能关注自己");
      const res = await this.$http.post('/social/follow', { userId: user.id, followId: targetId });
      if(res.data.code === 200) this.$message.success(res.data.msg);
    },

    // --- 工具函数 ---
    getImage(path) { return path ? '/api' + path : ''; },

    calculateProgress(project) {
      if(!project.money || project.money === 0) return 0;
      let p = (project.currentAmount / project.money) * 100;
      return parseInt(Math.min(100, p));
    },

    statusType(status) { return status === 1 ? 'primary' : (status === 2 ? 'success' : 'info'); },
    statusText(status) {
      const map = {0: '审核中', 1: '众筹中', 2: '成功', 3: '失败/已取消'};
      return map[status] || '未知';
    },

    // --- Web3 核心逻辑 ---
    async getWeb3AndContract() {
      if (typeof window.ethereum === 'undefined') {
        this.$message.warning("请安装 MetaMask 插件");
        return null;
      }
      const web3 = new Web3(window.ethereum);
      await window.ethereum.request({ method: 'eth_requestAccounts' });
      const accounts = await web3.eth.getAccounts();

      if (!this.contractAddress) {
        this.$message.error("合约地址未配置，请检查前端代码");
        return null;
      }
      const contract = new web3.eth.Contract(this.contractAbi, this.contractAddress);
      return { web3, account: accounts[0], contract };
    },

    // 1. 支持项目 (包含核心诊断逻辑)
    async handleSupport(ret) {
      const userStr = localStorage.getItem("user");
      if(!userStr) return this.$router.push('/login');
      const user = JSON.parse(userStr);

      try {
        await this.$confirm(`确定要支持 ${ret.supportMoney} ETH 吗?`, '支付确认', {
          confirmButtonText: '唤起钱包支付',
          cancelButtonText: '取消',
          type: 'success'
        });

        this.loading = true;
        const ctx = await this.getWeb3AndContract();
        if(!ctx) return;

        console.log("=== 正在检查链上数据 ===");
        const chainProject = await ctx.contract.methods.campaigns(this.project.id).call();

        if (chainProject.endAt == 0) {
          this.$message.error(`严重错误：链上不存在ID=${this.project.id}的项目！请检查是否重置过Ganache但未清理数据库。`);
          this.loading = false;
          return;
        }

        if (chainProject.creator.toLowerCase() === ctx.account.toLowerCase()) {
          this.$message.error("操作被拒绝：您是该项目的发起人，不能支持自己的项目！请在MetaMask切换账号。");
          this.loading = false;
          return;
        }

        const amountWei = ctx.web3.utils.toWei(ret.supportMoney.toString(), 'ether');

        await ctx.contract.methods.pledge(this.project.id).send({
          from: ctx.account,
          value: amountWei,
          gas: 500000
        });

        this.$message.success("链上支付成功！正在生成订单...");

        const orderData = {
          userId: user.id,
          projectId: this.project.id,
          returnId: ret.id,
          amount: ret.supportMoney,
          count: 1,
          shippingAddress: "用户钱包端存证地址: " + ctx.account
        };

        await this.$http.post('/order/add', orderData);

        this.$message.success("支持成功！");
        this.loadDetail(this.project.id);
      } catch (e) {
        console.error(e);
        if(e !== 'cancel') {
          let msg = "支付失败";
          if(e.message) {
            if(e.message.includes("Not started")) msg = "项目尚未开始";
            else if(e.message.includes("Ended")) msg = "项目已结束";
            else if(e.message.includes("Project is cancelled")) msg = "项目已被取消";
            else if(e.message.includes("Creator cannot pledge")) msg = "发起人不能支持自己";
          }
          this.$message.error(msg);
        }
      } finally {
        this.loading = false;
      }
    },

    // 2. 提款
    async handleClaim() {
      try {
        if (this.project.currentAmount < this.project.money) {
          return this.$message.warning("未达到目标金额，无法提款");
        }
        await this.$confirm('确认提取合约中的资金吗？', '提款确认', { type: 'warning' });
        this.loading = true;
        const ctx = await this.getWeb3AndContract();
        if(!ctx) return;

        await ctx.contract.methods.claim(this.project.id).send({
          from: ctx.account,
          gas: 500000
        });

        this.$message.success("提款成功！");
        this.loadDetail(this.project.id);
      } catch (e) {
        console.error(e);
        if(e !== 'cancel') this.$message.error("提款失败: " + (e.message || "未知错误"));
      } finally {
        this.loading = false;
      }
    },

    // 3. 退款
    async handleRefund() {
      try {
        await this.$confirm('确认申请退款吗？', '退款确认', { type: 'warning' });
        this.loading = true;
        const ctx = await this.getWeb3AndContract();
        if(!ctx) return;

        await ctx.contract.methods.refund(this.project.id).send({
          from: ctx.account,
          gas: 500000
        });

        this.$message.success("退款成功！");
        this.loadDetail(this.project.id);
      } catch (e) {
        console.error(e);
        if(e !== 'cancel') this.$message.error("退款失败: " + (e.message || "未知错误"));
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped>
.detail-container { width: 1100px; margin: 30px auto; }
.main-image { width: 100%; height: 400px; object-fit: cover; border-radius: 4px; margin-bottom: 20px; }
.desc-text { line-height: 1.8; color: #333; font-size: 15px; }
.intro { color: #666; font-size: 16px; margin-bottom: 20px; }
.detail-block { margin-bottom: 20px; }
.detail-text { font-size: 16px; line-height: 1.8; color: #333; white-space: pre-wrap; }
.detail-img { max-width: 100%; border-radius: 4px; margin-top: 10px; display: block; }
.data-item { text-align: center; margin-bottom: 15px; }
.num { font-size: 32px; font-weight: bold; color: #F56C6C; }
.data-row { display: flex; justify-content: space-between; margin-top: 10px; font-size: 14px; color: #666; }
.return-card { border: 1px solid #ebeef5; padding: 15px; border-radius: 4px; margin-bottom: 15px; transition: all 0.3s; background: #fff; }
.return-card:hover { border-color: #409EFF; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1); }
.return-title { font-weight: bold; font-size: 16px; margin-bottom: 5px; color: #303133; }
.price { font-size: 18px; font-weight: bold; color: #F56C6C; margin-bottom: 10px; }
.content { font-size: 14px; color: #606266; margin-bottom: 10px; }
.meta { font-size: 12px; color: #909399; display: flex; justify-content: space-between; }
.admin-card { border: 1px solid #fad338; background-color: #fdf6ec; }
.tips { font-size: 13px; color: #e6a23c; margin-bottom: 10px; }
.action-icons { display: flex; align-items: center; }
.icon-btn { cursor: pointer; display: flex; flex-direction: column; align-items: center; font-size: 14px; color: #666; padding: 0 10px; transition: all 0.2s; }
.icon-btn:hover { color: #409EFF; }
.icon-btn i { font-size: 24px; margin-bottom: 4px; transition: all 0.2s; }
.icon-btn:hover i { color: #409EFF !important; transform: scale(1.1); }
</style>