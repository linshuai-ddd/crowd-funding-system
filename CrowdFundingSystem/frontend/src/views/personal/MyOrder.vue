<template>
  <div>
    <div class="panel-title">全周期订单存证追踪</div>

    <div class="list-header">
      <el-row>
        <el-col :span="8">项目信息</el-col>
        <el-col :span="4" class="text-center">收货实体地址</el-col>
        <el-col :span="3" class="text-center">支持金额</el-col>
        <el-col :span="4" class="text-center">订单时间</el-col>
        <el-col :span="2" class="text-center">履约状态</el-col>
        <el-col :span="3" class="text-center">链下管控操作</el-col>
      </el-row>
    </div>

    <div v-if="orderList.length === 0" class="empty-box">
      <i class="el-icon-shopping-cart-2"></i>
      <p>您还没有支持过任何众筹项目</p>
      <el-button type="primary" size="small" @click="$router.push('/')">去发现项目</el-button>
    </div>

    <div v-for="item in orderList" :key="item.order.id" class="order-item">
      <div class="item-meta">
        <span>存证交易单号：{{ item.order.orderNum }}</span>
        <span style="margin-left: 20px;" v-if="item.order.trackingNumber">
          物流追踪号：{{ item.order.courierCompany }} ({{ item.order.trackingNumber }})
        </span>

        <span v-if="item.order.isDispute === 1" style="color: #E6A23C; margin-left: 20px; font-weight: bold;">
          <i class="el-icon-warning"></i> 维权仲裁处理中
        </span>
        <span v-if="item.order.isDispute === 2" style="color: #67C23A; margin-left: 20px; font-weight: bold;">
          <i class="el-icon-success"></i> 维权已解决(同意退款)
        </span>
      </div>

      <el-row type="flex" align="middle" class="item-body">
        <el-col :span="8">
          <div class="info-box" @click="goToDetail(item.project)">
            <img :src="getImage(item.project ? item.project.headerImage : '')" class="thumb">
            <div class="title">{{ item.project ? item.project.projectName : '项目已下架/失效' }}</div>
          </div>
        </el-col>

        <el-col :span="4" class="text-center">
          <span style="font-size: 13px; color: #666;">
            {{ item.order.shippingAddress || '暂未填写' }}
          </span>
        </el-col>

        <el-col :span="3" class="text-center">
          <span class="money-text">{{ item.order.amount }} ETH</span>
        </el-col>

        <el-col :span="4" class="text-center">
          <span style="font-size: 12px; color: #999;">{{ item.order.createTime | formatDate }}</span>
        </el-col>

        <el-col :span="2" class="text-center">
          <el-tag v-if="item.order.logisticsStatus === '已退款'" type="info" size="small">已退款</el-tag>
          <el-tag v-else-if="item.order.logisticsStatus === '已签收'" type="success" size="small">已签收</el-tag>
          <el-tag v-else-if="item.order.logisticsStatus === '已发货'" type="warning" size="small">已发货</el-tag>
          <el-tag v-else type="primary" size="small">{{ item.order.logisticsStatus || '待发货' }}</el-tag>
        </el-col>

        <el-col :span="3" class="text-center">
          <el-button
              v-if="item.order.logisticsStatus === '待发货' || !item.order.logisticsStatus"
              type="text" size="small" icon="el-icon-edit"
              @click="openAddressDialog(item.order)">
            修改地址
          </el-button>

          <template v-if="item.order.logisticsStatus === '已发货'">
            <el-button
                type="text" size="small" style="color: #67C23A" icon="el-icon-circle-check"
                @click="handleConfirmReceive(item.order)">
              确认收货
            </el-button>
            <el-button
                type="text" size="small" style="color: #909399" icon="el-icon-truck"
                @click="viewLogistics(item.order)">
              查看物流
            </el-button>
            <el-button
                v-if="item.order.isDispute === 0"
                type="text" size="small" style="color: #E6A23C" icon="el-icon-warning-outline"
                @click="openDisputeDialog(item.order.id)">
              维权申诉
            </el-button>
          </template>

          <el-button
              v-if="item.order.logisticsStatus === '已签收'"
              type="text" size="small" style="color: #909399" icon="el-icon-truck"
              @click="viewLogistics(item.order)">
            物流记录
          </el-button>

          <el-button
              v-if="item.project && item.project.status === 3 && item.order.logisticsStatus !== '已退款'"
              type="text" size="small" style="color: #F56C6C" icon="el-icon-refresh-left"
              @click="handleRefund(item.order.id)">
            调用合约退款
          </el-button>
        </el-col>
      </el-row>
    </div>

    <el-dialog title="更新链下配送实体坐标" :visible.sync="addressVisible" width="400px">
      <el-form>
        <el-form-item label="详细收货地址">
          <el-input type="textarea" v-model="newAddress" placeholder="请输入省市区及详细门牌号"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addressVisible = false" size="small">取 消</el-button>
        <el-button type="primary" @click="submitAddress" size="small">确 认 更 新</el-button>
      </span>
    </el-dialog>

    <el-dialog title="发起去中心化仲裁申诉" :visible.sync="disputeVisible" width="400px">
      <el-form>
        <el-form-item label="申诉原因 (存证上链)">
          <el-input type="textarea" v-model="disputeReason" placeholder="请详细描述项目方违约情况..."></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="disputeVisible = false" size="small">取 消</el-button>
        <el-button type="warning" @click="submitDispute" size="small">提 交 申 诉</el-button>
      </span>
    </el-dialog>

    <el-dialog title="链下履约记录 (模拟)" :visible.sync="logisticsVisible" width="500px">
      <div v-if="currentOrder">
        <p style="margin-bottom: 10px; font-size: 14px;">
          <i class="el-icon-box" style="margin-right: 5px;"></i>
          <strong>承运公司：</strong>{{ currentOrder.courierCompany || '暂无信息' }}
        </p>
        <p style="margin-bottom: 20px; font-size: 14px;">
          <i class="el-icon-document" style="margin-right: 5px;"></i>
          <strong>运单编号：</strong>{{ currentOrder.trackingNumber || '暂无信息' }}
        </p>

        <el-timeline>
          <el-timeline-item
              v-if="currentOrder.logisticsStatus === '已签收'"
              icon="el-icon-check" color="#67C23A" size="large" :timestamp="currentOrder.receiveTime | formatDate">
            【已签收】包裹已成功送达，智能合约已完成资金清算。
          </el-timeline-item>
          <el-timeline-item
              v-else
              icon="el-icon-loading" color="#409EFF" size="large" timestamp="刚刚更新">
            【派件中】快递员正在为您派件，请保持电话畅通。
          </el-timeline-item>
          <el-timeline-item timestamp="12小时前">
            【运输中】包裹已到达您所在城市的分拨中心。
          </el-timeline-item>
          <el-timeline-item color="#909399" :timestamp="currentOrder.deliveryTime | formatDate">
            【已揽收】您的包裹已由 {{ currentOrder.courierCompany || '承运方' }} 揽收。
          </el-timeline-item>
        </el-timeline>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="logisticsVisible = false" size="small">关 闭</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
export default {
  data() {
    return {
      orderList: [],

      // 弹窗控制
      addressVisible: false,
      newAddress: '',
      disputeVisible: false,
      disputeReason: '',
      currentOrderId: null,

      // 【新增】物流弹窗控制
      logisticsVisible: false,
      currentOrder: null,
    }
  },
  created() {
    this.loadMyOrders();
  },
  filters: {
    formatDate(val) {
      if(!val) return '';
      return val.replace('T', ' ');
    }
  },
  methods: {
    async loadMyOrders() {
      const userStr = localStorage.getItem("user");
      if(!userStr) return this.$router.push('/login');
      const user = JSON.parse(userStr);

      const res = await this.$http.get('/order/my', {
        params: { userId: user.id }
      });
      if(res.data.code === 200) {
        this.orderList = res.data.data;
      }
    },

    getImage(path) {
      return path ? '/api' + path : 'https://via.placeholder.com/100x75?text=No+Image';
    },

    goToDetail(project) {
      if(project && project.id) {
        this.$router.push('/project/detail/' + project.id);
      }
    },

    openAddressDialog(order) {
      this.currentOrderId = order.id;
      this.newAddress = order.shippingAddress || '';
      this.addressVisible = true;
    },
    async submitAddress() {
      if(!this.newAddress) return this.$message.error("地址不能为空");
      const res = await this.$http.post(`/order/updateAddress?orderId=${this.currentOrderId}&address=${this.newAddress}`);
      if(res.data.code === 200) {
        this.$message.success(res.data.data);
        this.addressVisible = false;
        this.loadMyOrders();
      } else {
        this.$message.error(res.data.msg);
      }
    },

    openDisputeDialog(orderId) {
      this.currentOrderId = orderId;
      this.disputeReason = '';
      this.disputeVisible = true;
    },
    async submitDispute() {
      if(!this.disputeReason) return this.$message.error("申诉原因不能为空");
      const res = await this.$http.post(`/order/dispute?orderId=${this.currentOrderId}&reason=${this.disputeReason}`);
      if(res.data.code === 200) {
        this.$message.success(res.data.data);
        this.disputeVisible = false;
        this.loadMyOrders();
      } else {
        this.$message.error(res.data.msg);
      }
    },

    async handleRefund(orderId) {
      await this.$confirm('众筹项目已宣告失败，确认调用智能合约 Refund 接口取回资产吗？', '链上操作确认', {
        confirmButtonText: '确认调用',
        cancelButtonText: '取消',
        type: 'error'
      });

      const res = await this.$http.post('/order/refund?orderId=' + orderId);
      if(res.data.code === 200) {
        this.$message.success(res.data.data);
        this.loadMyOrders();
      } else {
        this.$message.error(res.data.msg);
      }
    },

    // ================== 【新增】物流与收货逻辑 ==================
    viewLogistics(order) {
      this.currentOrder = order;
      this.logisticsVisible = true;
    },

    handleConfirmReceive(order) {
      this.$confirm('确认收货后，智能合约将自动清算资金给项目方。请确保您已收到实物回报！', '触发链上结算', {
        confirmButtonText: '调用 MetaMask 签名',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 模拟交互延迟，制造真实感
        this.$message({
          message: '正在唤起 Web3 钱包发起交易签名...',
          type: 'info',
          duration: 2000
        });

        setTimeout(async () => {
          // 模拟生成链上 Tx Hash
          const mockTxHash = "0x" + Math.random().toString(16).slice(2, 12) + "..." + Math.random().toString(16).slice(2, 10);

          let params = new URLSearchParams();
          params.append('orderId', order.id);
          params.append('txHash', mockTxHash);

          const res = await this.$http.post('/order/confirmReceive', params);
          if (res.data.code === 200) {
            this.$message.success("链上确认成功！资金已结算至项目方账户。");
            this.loadMyOrders();
          } else {
            this.$message.error(res.data.msg);
          }
        }, 1500); // 1.5秒后请求接口
      }).catch(() => {
        this.$message.info('已取消签名');
      });
    }
  }
}
</script>

<style scoped>
/* 原版精美样式完整保留 */
.panel-title { font-size: 18px; font-weight: bold; margin-bottom: 20px; }
.list-header { background: #f5f7fa; padding: 10px 20px; color: #909399; font-size: 13px; margin-bottom: 20px; }
.text-center { text-align: center; }

.order-item { border: 1px solid #ebeef5; margin-bottom: 20px; transition: all 0.3s; border-radius: 6px; overflow: hidden; }
.order-item:hover { box-shadow: 0 2px 12px 0 rgba(0,0,0,.1); border-color: #409EFF; }

.item-meta { background: #fdfdfd; padding: 8px 20px; border-bottom: 1px solid #ebeef5; color: #999; font-size: 12px; display: flex; align-items: center;}

.item-body { padding: 20px; }

.info-box { display: flex; align-items: center; cursor: pointer; }
.thumb { width: 80px; height: 60px; object-fit: cover; margin-right: 15px; border-radius: 4px; border: 1px solid #eee; }
.title { font-size: 14px; color: #333; font-weight: bold; }
.title:hover { color: #409EFF; }

.money-text { font-weight: bold; color: #F56C6C; }

.empty-box { text-align: center; padding: 60px; color: #999; }
.empty-box i { font-size: 40px; margin-bottom: 10px; }

/* 调整按钮间距 */
.el-button+.el-button {
  margin-left: 0;
  margin-top: 5px;
}
</style>