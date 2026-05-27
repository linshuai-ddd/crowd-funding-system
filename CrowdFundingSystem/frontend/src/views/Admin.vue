<template>
  <div class="admin-container">
    <div class="admin-aside">
      <div class="logo">管理中心</div>
      <el-menu
          :default-active="currentMenu"
          class="el-menu-vertical"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          @select="handleMenuSelect">

        <el-menu-item index="dashboard">
          <i class="el-icon-s-data"></i>
          <span slot="title">数据看板</span>
        </el-menu-item>
        <el-menu-item index="user">
          <i class="el-icon-user"></i>
          <span slot="title">用户管理</span>
        </el-menu-item>
        <el-menu-item index="project">
          <i class="el-icon-menu"></i>
          <span slot="title">项目管理</span>
        </el-menu-item>
        <el-menu-item index="order">
          <i class="el-icon-s-order"></i>
          <span slot="title">全站订单审计</span>
        </el-menu-item>
        <el-menu-item index="comment">
          <i class="el-icon-chat-dot-round"></i>
          <span slot="title">评价管理</span>
        </el-menu-item>
        <el-menu-item index="banner">
          <i class="el-icon-picture"></i>
          <span slot="title">首页轮播图管理</span>
        </el-menu-item>
        <el-menu-item index="audit">
          <i class="el-icon-warning-outline"></i>
          <span slot="title">风控与审计</span>
        </el-menu-item>
      </el-menu>
    </div>

    <div class="admin-main">
      <div class="admin-header">
        <div class="breadcrumb">首页 / {{ menuTitle }}</div>
        <el-button type="text" icon="el-icon-s-home" @click="$router.push('/')">返回前台</el-button>
      </div>

      <div class="content-box">
        <div v-if="currentMenu === 'dashboard'">
          <el-row :gutter="20" class="data-cards">
            <el-col :span="8">
              <el-card shadow="hover" class="box-card color-blue">
                <div class="card-title">平台总用户数</div>
                <div class="card-number">{{ dashboardData.totalUsers }} <span class="unit">人</span></div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover" class="box-card color-green">
                <div class="card-title">累计众筹项目</div>
                <div class="card-number">{{ dashboardData.totalProjects }} <span class="unit">个</span></div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover" class="box-card color-orange">
                <div class="card-title">履约订单总数</div>
                <div class="card-number">{{ dashboardData.totalOrders }} <span class="unit">笔</span></div>
              </el-card>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="12">
              <el-card shadow="hover">
                <div id="projectTrendChart" style="width: 100%; height: 350px;"></div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card shadow="hover">
                <div id="orderTrendChart" style="width: 100%; height: 350px;"></div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <div v-if="currentMenu === 'banner'">
          <div style="margin-bottom: 15px;">
            <el-button type="primary" icon="el-icon-plus" @click="openBannerDialog">新增轮播图</el-button>
          </div>

          <el-table :data="bannerList" border v-loading="loading">
            <el-table-column prop="sort" label="排序权重" width="80" align="center"></el-table-column>
            <el-table-column label="图片预览" width="150" align="center">
              <template slot-scope="scope">
                <img :src="getImage(scope.row.imageUrl)" style="width: 100px; height: 50px; object-fit: cover; border-radius: 4px;">
              </template>
            </el-table-column>
            <el-table-column prop="title" label="主标题" min-width="150"></el-table-column>
            <el-table-column prop="subtitle" label="副标题" min-width="200" show-overflow-tooltip></el-table-column>
            <el-table-column label="状态" width="120" align="center">
              <template slot-scope="scope">
                <el-switch
                    v-model="scope.row.status"
                    :active-value="1"
                    :inactive-value="0"
                    active-color="#13ce66"
                    inactive-color="#ff4949"
                    @change="handleBannerStatusChange(scope.row)">
                </el-switch>
                <span style="margin-left: 8px; font-size: 12px; color: #909399">
                  {{ scope.row.status === 1 ? '显示' : '隐藏' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template slot-scope="scope">
                <el-popconfirm title="确定删除这张轮播图吗？" @confirm="deleteBanner(scope.row.id)">
                  <el-button slot="reference" type="danger" size="mini" icon="el-icon-delete">删除</el-button>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-if="currentMenu === 'user'">
          <el-table :data="userList" border v-loading="loading">
            <el-table-column prop="id" label="用户ID" width="100" align="center"></el-table-column>
            <el-table-column prop="username" label="用户名" align="center"></el-table-column>
            <el-table-column label="账号状态" width="150" align="center">
              <template slot-scope="scope">
                <el-switch
                    v-model="scope.row.status"
                    :active-value="0"
                    :inactive-value="1"
                    active-color="#13ce66"
                    inactive-color="#ff4949"
                    @change="handleStatusChange(scope.row)">
                </el-switch>
                <span style="margin-left: 10px; font-size: 12px; color: #909399">
                  {{ scope.row.status === 0 ? '正常' : '封禁' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="当前角色" width="120" align="center">
              <template slot-scope="scope">
                <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'success'">
                  {{ scope.row.role === 'admin' ? '管理员' : '用户' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="权限操作" width="150" align="center">
              <template slot-scope="scope">
                <el-button size="mini" type="primary" plain
                           @click="changeRole(scope.row, scope.row.role === 'admin' ? 'user' : 'admin')">
                  {{ scope.row.role === 'admin' ? '降级' : '提权' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-if="currentMenu === 'comment'">
          <el-table :data="commentList" border v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
            <el-table-column prop="userId" label="评论人ID" width="100" align="center"></el-table-column>
            <el-table-column prop="content" label="评论内容" min-width="300"></el-table-column>
            <el-table-column label="发布时间" width="180" align="center">
              <template slot-scope="scope">{{ scope.row.createTime | formatDate }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template slot-scope="scope">
                <el-button type="danger" size="mini" icon="el-icon-delete" @click="deleteComment(scope.row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-if="currentMenu === 'order'">
          <div style="margin-bottom: 15px;">
            <el-alert title="提示：管理员可在此核验商家物流的真实性，或强制删除违规死单" type="warning" show-icon :closable="false"></el-alert>
          </div>
          <el-table :data="orderList" border v-loading="loading">
            <el-table-column prop="orderNum" label="存证交易单号" width="180" align="center"></el-table-column>
            <el-table-column label="支持项目" min-width="150" prop="projectName"></el-table-column>
            <el-table-column prop="amount" label="金额(ETH)" width="100" align="center">
              <template slot-scope="scope"><b style="color: #F56C6C;">{{ scope.row.amount }}</b></template>
            </el-table-column>

            <el-table-column label="履约状态" width="100" align="center">
              <template slot-scope="scope">
                <el-tag :type="scope.row.logisticsStatus === '已发货' ? 'success' : (scope.row.logisticsStatus === '已签收' ? 'warning' : 'info')" size="small">
                  {{ scope.row.logisticsStatus || '待发货' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="物流商与单号" width="180" align="center">
              <template slot-scope="scope">
                <div v-if="scope.row.trackingNumber">
                  {{ scope.row.courierCompany }}<br>
                  <span style="font-size:12px; color:#666">{{ scope.row.trackingNumber }}</span>
                </div>
                <span v-else style="color:#999">-</span>
              </template>
            </el-table-column>

            <el-table-column prop="createTime" label="存证时间" width="160" align="center">
              <template slot-scope="scope">{{ scope.row.createTime | formatDate }}</template>
            </el-table-column>

            <el-table-column label="操作" width="160" align="center" fixed="right">
              <template slot-scope="scope">
                <el-button
                    type="primary" size="mini" plain
                    v-if="scope.row.logisticsStatus === '已发货' || scope.row.logisticsStatus === '已签收'"
                    @click="verifyLogistics(scope.row)">
                  核验单号
                </el-button>
                <el-popconfirm title="确定强制删除此订单吗？" @confirm="deleteOrder(scope.row.id)" style="margin-left: 5px;">
                  <el-button slot="reference" type="danger" size="mini" icon="el-icon-delete"></el-button>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </div>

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

        <div v-if="currentMenu === 'project'">
          <div class="filter-container">
            <el-select v-model="filterCategory" placeholder="类型" clearable style="width: 120px;">
              <el-option label="公益" value="公益"></el-option>
              <el-option label="艺术" value="艺术"></el-option>
              <el-option label="科技" value="科技"></el-option>
            </el-select>
            <el-input v-model="searchKeyword" placeholder="项目名" style="width: 200px;" @keyup.enter.native="handleFilter"></el-input>
            <el-button type="primary" icon="el-icon-search" @click="handleFilter">查询</el-button>
          </div>

          <el-tabs v-model="projectTab" @tab-click="handleFilter" style="margin-top: 10px;">
            <el-tab-pane label="全部" name="all"></el-tab-pane>
            <el-tab-pane label="待审核" name="pending"></el-tab-pane>
            <el-tab-pane label="已成功" name="success"></el-tab-pane>
          </el-tabs>

          <el-table :data="projectTableData" border v-loading="loading">
            <el-table-column prop="id" label="编号" width="80" align="center"></el-table-column>
            <el-table-column label="项目名称" min-width="200">
              <template slot-scope="scope">
                <img :src="getImage(scope.row.headerImage)" style="width: 40px; height: 30px; margin-right: 10px; border-radius: 4px; vertical-align: middle;">
                <span class="link-type" @click="openAudit(scope.row)">{{ scope.row.projectName }}</span>
              </template>
            </el-table-column>
            <el-table-column label="已筹金额" width="120" align="center">
              <template slot-scope="scope">{{ scope.row.currentAmount }} / {{ scope.row.money }} ETH</template>
            </el-table-column>
            <el-table-column label="状态" width="100" align="center">
              <template slot-scope="scope">
                <el-tag :type="statusType(scope.row.status)" size="small">{{ statusText(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template slot-scope="scope">
                <el-button type="text" @click="openAudit(scope.row)">{{ scope.row.status === 0 ? '去审核' : '查看' }}</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination background @current-change="handleCurrentChange" :current-page="currentPage" :page-size="pageSize" layout="total, prev, pager, next" :total="total" style="margin-top: 20px; text-align: right;"></el-pagination>
        </div>

        <div v-if="currentMenu === 'audit'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-card class="box-card">
                <div slot="header" class="clearfix">
                  <span><i class="el-icon-link"></i> 智能合约链上对账 (ETH)</span>
                  <el-button style="float: right; padding: 3px 0" type="text" @click="loadAuditData">手动同步</el-button>
                </div>
                <div style="font-size: 16px; line-height: 2;" v-loading="loading">
                  <p>本地 MySQL 统计资金池: <b>{{ auditData.dbTotal || 0 }} ETH</b></p>
                  <p>Web3j 节点同步合约余额: <b style="color:#67C23A">{{ auditData.contractTotal || 0 }} ETH</b></p>
                  <p>状态: <el-tag size="mini" type="success">{{ auditData.syncStatus }}</el-tag></p>
                  <p style="color:#909399; font-size:12px;">注: 微小差额为智能合约 Gas Fee 损耗与节点网络延迟导致。</p>
                </div>
              </el-card>
            </el-col>

            <el-col :span="12">
              <el-card class="box-card">
                <div slot="header" class="clearfix">
                  <span style="color: #F56C6C"><i class="el-icon-warning"></i> 风险监测预警</span>
                </div>
                <el-table :data="riskAlerts" size="small" v-loading="loading">
                  <el-table-column prop="level" label="等级" width="70">
                    <template slot-scope="scope">
                      <el-tag :type="scope.row.level==='高危'?'danger':'warning'" size="mini">{{scope.row.level}}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="type" label="类型" width="100"></el-table-column>
                  <el-table-column prop="desc" label="异常描述"></el-table-column>
                </el-table>
              </el-card>
            </el-col>
          </el-row>

          <el-row style="margin-top: 20px;">
            <el-col :span="24">
              <el-card class="box-card">
                <div slot="header" class="clearfix">
                  <span><i class="el-icon-document"></i> 系统操作日志与行为审计追踪</span>
                </div>
                <el-table :data="sysLogs" size="small" height="250" v-loading="loading" border>
                  <el-table-column label="操作时间" width="160" align="center">
                    <template slot-scope="scope">{{ scope.row.createTime | formatDate }}</template>
                  </el-table-column>
                  <el-table-column prop="adminName" label="操作人" width="120" align="center">
                    <template slot-scope="scope">
                      <el-tag size="mini">{{ scope.row.adminName }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="ipAddress" label="访问 IP" width="150" align="center"></el-table-column>
                  <el-table-column prop="action" label="变更数据快照/动作"></el-table-column>
                </el-table>
              </el-card>
            </el-col>
          </el-row>
        </div>

      </div>
    </div>

    <el-dialog :visible.sync="auditVisible" width="600px" title="项目详情">
      <div v-if="currentProject">
        <h3>{{ currentProject.projectName }}</h3>
        <p style="color: #666;">{{ currentProject.projectDescription }}</p>
        <img :src="getImage(currentProject.headerImage)" style="max-width: 100%;">
      </div>
      <span slot="footer" v-if="currentProject && currentProject.status === 0">
        <el-button type="danger" @click="handleAudit(3)">驳 回</el-button>
        <el-button type="primary" @click="handleAudit(1)">通 过</el-button>
      </span>
    </el-dialog>

    <el-dialog title="新增轮播图" :visible.sync="bannerDialogVisible" width="500px">
      <el-form :model="bannerForm" label-width="80px">
        <el-form-item label="上传图片">
          <el-upload
              class="avatar-uploader"
              action="/api/upload"
              :show-file-list="false"
              :on-success="handleUploadSuccess">
            <img v-if="bannerForm.imageUrl" :src="getImage(bannerForm.imageUrl)" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="主标题">
          <el-input v-model="bannerForm.title" placeholder="如：科技助力梦想"></el-input>
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="bannerForm.subtitle" placeholder="输入副标题描述"></el-input>
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="bannerForm.link" placeholder="如：/start"></el-input>
        </el-form-item>
        <el-form-item label="排序权重">
          <el-input-number v-model="bannerForm.sort" :min="1" label="排序权重"></el-input-number>
          <div style="font-size: 12px; color: #999;">数字越小越靠前</div>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="bannerDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitBanner">确 定</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
import * as echarts from 'echarts';
import Web3 from 'web3';
import { getContractConfig } from '@/utils/contractLoader';

export default {
  data() {
    return {
      currentMenu: 'dashboard',
      loading: false,
      dashboardData: { totalUsers: 0, totalProjects: 0, totalOrders: 0 },
      userList: [],
      orderList: [],
      allProjects: [],
      projectTableData: [],
      commentList: [],

      // 【新增】轮播图数据
      bannerList: [],
      bannerDialogVisible: false,
      bannerForm: { imageUrl: '', title: '', subtitle: '', link: '', sort: 1, status: 1 },

      projectTab: 'all',
      filterCategory: '',
      searchKeyword: '',
      currentPage: 1,
      pageSize: 10,
      total: 0,

      // 弹窗相关
      auditVisible: false,
      currentProject: null,
      detailsList: [],

      // 风控审计相关变量
      auditData: { dbTotal: 0, contractTotal: 0, syncStatus: '未同步' },
      riskAlerts: [],
      sysLogs: [],

      // 下架审核
      pendingOfflineList: [],
      offlineLoading: false,
      web3: null,
      contract: null,
      account: null,
    }
  },
  computed: {
    menuTitle() {
      const map = {
        dashboard: '数据看板',
        user: '用户管理',
        order: '全站订单审计',
        project: '项目管理',
        comment: '评价管理',
        banner: '首页轮播图管理', // 【新增】
        audit: '风控与审计'
      };
      return map[this.currentMenu];
    }
  },
  created() {
    this.handleMenuSelect('dashboard');
  },
  filters: {
    formatDate(val) { return val ? val.replace('T', ' ').substring(0, 16) : ''; }
  },
  methods: {
    handleMenuSelect(index) {
      this.currentMenu = index;
      if (index === 'dashboard') this.loadDashboardData();
      else if (index === 'user') this.loadUsers();
      else if (index === 'order') { this.loadOrders(); this.initContract(); this.loadPendingOffline(); }
      else if (index === 'project') this.loadProjects();
      else if (index === 'comment') this.loadComments();
      else if (index === 'banner') this.loadAdminBanners(); // 【新增】
      else if (index === 'audit') this.loadAuditData();
    },

    // ================= 【新增】轮播图管理方法 =================
    async loadAdminBanners() {
      this.loading = true;
      const res = await this.$http.get('/banner/admin/list');
      if (res.data.code === 200) {
        this.bannerList = res.data.data;
      }
      this.loading = false;
    },
    openBannerDialog() {
      this.bannerForm = { imageUrl: '', title: '', subtitle: '', link: '', sort: 1, status: 1 };
      this.bannerDialogVisible = true;
    },
    handleUploadSuccess(res) {
      if (res.code === 200) {
        this.bannerForm.imageUrl = res.data;
        this.$message.success("图片上传成功");
      } else {
        this.$message.error("图片上传失败");
      }
    },
    async submitBanner() {
      if (!this.bannerForm.imageUrl) return this.$message.error("请先上传图片");
      const res = await this.$http.post('/banner/add', this.bannerForm);
      if (res.data.code === 200) {
        this.$message.success("新增成功");
        this.bannerDialogVisible = false;
        this.loadAdminBanners();
      }
    },
    async deleteBanner(id) {
      const res = await this.$http.post('/banner/delete?id=' + id);
      if (res.data.code === 200) {
        this.$message.success("删除成功");
        this.loadAdminBanners();
      }
    },
    async handleBannerStatusChange(row) {
      const res = await this.$http.post('/banner/update', row);
      if (res.data.code === 200) {
        this.$message.success("状态更新成功");
      }
    },
    // =======================================================

    async loadAuditData() {
      this.loading = true;
      try {
        const resSync = await this.$http.get('/admin/audit/contractSync');
        if(resSync.data.code === 200) {
          this.auditData = resSync.data.data;
        }
        const resAlert = await this.$http.get('/admin/audit/riskAlerts');
        if(resAlert.data.code === 200) {
          this.riskAlerts = resAlert.data.data;
        }
        const resLogs = await this.$http.get('/admin/audit/logs');
        if(resLogs.data.code === 200) {
          this.sysLogs = resLogs.data.data;
        }
      } catch (error) {
        console.error("加载审计数据失败", error);
      }
      this.loading = false;
    },

    async initContract() {
      // 每次使用时新建，不缓存（避免 web3 v4 兼容问题）
    },

    async loadPendingOffline() {
      this.offlineLoading = true;
      try {
        const res = await this.$http.get('/project/pending-offline');
        if (res.data.code === 200) this.pendingOfflineList = res.data.data;
      } catch (e) { console.error(e); }
      finally { this.offlineLoading = false; }
    },

    async approveOffline(projectId, approved) {
      const action = approved ? '批准' : '拒绝';
      try {
        await this.$confirm(`确定${action}该下架申请吗？`, '提示', { type: 'warning' });
        if (approved && window.ethereum) {
          const config = await getContractConfig();
          const web3 = new Web3(window.ethereum);
          await window.ethereum.request({ method: 'eth_requestAccounts' });
          const accounts = await web3.eth.getAccounts();
          const contract = new web3.eth.Contract(config.abi, config.address);
          try {
            await contract.methods.cancelProject(projectId).send({ from: accounts[0], gas: 500000 });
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
          this.loadOrders();
        } else {
          this.$message.error(res.data.msg);
        }
      } catch (e) {
        if (e !== 'cancel') console.error(e);
      }
    },

    async verifyLogistics(row) {
      const tips = `您正在核查 [${row.orderNum}] 的物流信息：\n物流商：${row.courierCompany}\n单号：${row.trackingNumber}\n确认无误并将其记录至审计日志中吗？`;
      this.$confirm(tips, '系统审计核验', {
        confirmButtonText: '确认真实有效',
        cancelButtonText: '取消核查',
        type: 'warning'
      }).then(async () => {
        let params = new URLSearchParams();
        params.append('orderId', row.id);
        const res = await this.$http.post('/order/admin/verifyLogistics', params);
        if (res.data.code === 200) {
          this.$message.success("审计记录成功！您可以在【风控与审计】页查看。");
        } else {
          this.$message.error(res.data.msg);
        }
      }).catch(() => {});
    },

    async handleStatusChange(row) {
      const res = await this.$http.post('/user/updateStatus', row);
      if(res.data.code === 200) this.$message.success("用户状态已更新");
    },
    async loadUsers() {
      this.loading = true;
      const res = await this.$http.get('/user/list');
      if(res.data.code === 200) this.userList = res.data.data;
      this.loading = false;
    },
    async changeRole(row, newRole) {
      await this.$confirm(`确定修改该用户权限？`);
      const res = await this.$http.post('/user/updateRole', { id: row.id, role: newRole });
      if(res.data.code === 200) { this.$message.success("修改成功"); this.loadUsers(); }
    },
    async loadComments() {
      this.loading = true;
      const res = await this.$http.get('/comment/list/all');
      if(res.data.code === 200) this.commentList = res.data.data;
      this.loading = false;
    },
    async deleteComment(id) {
      await this.$confirm("确定删除该条违规评价吗？");
      const res = await this.$http.post('/comment/delete?id=' + id);
      if(res.data.code === 200) { this.$message.success("删除成功"); this.loadComments(); }
    },
    async loadDashboardData() {
      this.loading = true;
      const res = await this.$http.get('/admin/dashboard/statistics');
      if(res.data.code === 200) {
        this.dashboardData = res.data.data;
        this.$nextTick(() => {
          this.initProjectChart(res.data.data.months, res.data.data.projectTrend);
          this.initOrderChart(res.data.data.months, res.data.data.orderTrend);
        });
      }
      this.loading = false;
    },
    initProjectChart(m, d) {
      let chartDOM = document.getElementById('projectTrendChart');
      if(!chartDOM) return;
      let chart = echarts.init(chartDOM);
      chart.setOption({ title: { text: '项目发布趋势', left: 'center' }, tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: m }, yAxis: { type: 'value' }, series: [{ data: d, type: 'line', smooth: true, areaStyle: { opacity: 0.2 }, itemStyle: { color: '#409EFF' } }] });
    },
    initOrderChart(m, d) {
      let chartDOM = document.getElementById('orderTrendChart');
      if(!chartDOM) return;
      let chart = echarts.init(chartDOM);
      chart.setOption({ title: { text: '订单履约趋势', left: 'center' }, tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: m }, yAxis: { type: 'value' }, series: [{ data: d, type: 'bar', barWidth: '40%', itemStyle: { color: '#67C23A' } }] });
    },
    async loadOrders() {
      this.loading = true;
      const res = await this.$http.get('/order/list/all');
      if(res.data.code === 200) this.orderList = res.data.data;
      this.loading = false;
    },
    async deleteOrder(id) {
      const res = await this.$http.post('/order/delete?id=' + id);
      if(res.data.code === 200) { this.$message.success("删除成功"); this.loadOrders(); }
    },
    async loadProjects() {
      this.loading = true;
      const res = await this.$http.get('/project/list/all');
      if(res.data.code === 200) { this.allProjects = res.data.data; this.handleFilter(); }
      this.loading = false;
    },
    handleFilter() { this.currentPage = 1; this.filterAndPaginate(); },
    filterAndPaginate() {
      let f = this.allProjects;
      if (this.projectTab === 'pending') f = f.filter(i => i.status === 0);
      else if (this.projectTab === 'success') f = f.filter(i => i.status === 2);
      if (this.filterCategory) f = f.filter(i => i.projectCategory === this.filterCategory);
      if (this.searchKeyword) f = f.filter(i => i.projectName.toLowerCase().includes(this.searchKeyword.toLowerCase()));
      this.total = f.length;
      this.projectTableData = f.slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize);
    },
    handleCurrentChange(val) { this.currentPage = val; this.filterAndPaginate(); },
    openAudit(row) { this.currentProject = row; this.auditVisible = true; },
    async handleAudit(s) {
      const res = await this.$http.post('/project/updateStatus', { id: this.currentProject.id, status: s });
      if(res.data.code === 200) { this.$message.success("操作成功"); this.auditVisible = false; this.loadProjects(); }
    },
    getImage(path) {
      if(!path) return '';
      if(path.startsWith('http')) return path;
      return '/api' + path;
    },
    statusType(s) { return s===1?'primary':(s===2?'success':(s===3?'danger':'info')); },
    statusText(s) { const map={0:'待审核',1:'众筹中',2:'成功',3:'失败'}; return map[s]||'未知'; }
  }
}
</script>

<style scoped>
.admin-container { display: flex; height: 100vh; background-color: #f0f2f5; }
.admin-aside { width: 220px; background-color: #304156; color: #fff; }
.admin-aside .logo { height: 60px; line-height: 60px; text-align: center; font-size: 20px; font-weight: bold; background-color: #2b3649; }
.el-menu-vertical { border-right: none; }
.admin-main { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.admin-header { height: 60px; background: #fff; display: flex; justify-content: space-between; align-items: center; padding: 0 20px; box-shadow: 0 1px 4px rgba(0,21,41,.08); }
.content-box { flex: 1; padding: 20px; overflow-y: auto; }
.data-cards .el-card { border-radius: 8px; color: #fff; border: none; margin-bottom: 20px; }
.color-blue { background: linear-gradient(135deg, #409EFF, #73b3fb); }
.color-green { background: linear-gradient(135deg, #67C23A, #95d475); }
.color-orange { background: linear-gradient(135deg, #E6A23C, #f3d19e); }
.card-title { font-size: 14px; margin-bottom: 10px; opacity: 0.9; }
.card-number { font-size: 28px; font-weight: bold; }
.link-type { color: #409EFF; cursor: pointer; }
.filter-container { margin-bottom: 15px; display: flex; gap: 10px; }

/* 【新增】轮播图上传组件的样式 */
.avatar-uploader .el-upload { border: 1px dashed #d9d9d9; border-radius: 6px; cursor: pointer; position: relative; overflow: hidden; }
.avatar-uploader .el-upload:hover { border-color: #409EFF; }
.avatar-uploader-icon { font-size: 28px; color: #8c939d; width: 178px; height: 178px; line-height: 178px; text-align: center; border: 1px dashed #d9d9d9; }
.avatar { width: 178px; height: 178px; display: block; object-fit: cover; }
</style>