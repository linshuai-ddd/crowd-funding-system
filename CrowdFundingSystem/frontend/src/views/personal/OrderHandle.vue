<template>
  <div>
    <div class="panel-header">
      <div class="panel-title">售后订单与发货处理</div>
      <div style="font-size: 12px; color: #666; margin-top: 5px;">
        此处显示您发起的项目订单。可进行物流发货及处理买家标记为有问题的售后申诉。
      </div>
    </div>

    <el-card shadow="never">
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNum" label="订单号" width="180"></el-table-column>
        <el-table-column prop="projectName" label="所属项目"></el-table-column>
        <el-table-column prop="amount" label="订单金额">
          <template slot-scope="scope">
            <span style="color: #F56C6C; font-weight: bold;">{{ scope.row.amount }} ETH</span>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="买家ID" width="80"></el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="160">
          <template slot-scope="scope">{{ scope.row.createTime | formatDate }}</template>
        </el-table-column>

        <el-table-column label="问题描述/状态">
          <template slot-scope="scope">
            <span v-if="scope.row.disputeReason" style="color: #E6A23C">{{ scope.row.disputeReason }}</span>
            <span v-else style="color: #909399">正常订单</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="260">
          <template slot-scope="scope">
            <template v-if="scope.row.disputeReason">
              <el-button type="success" size="mini" @click="handleAudit(scope.row, true)">同意退款</el-button>
              <el-button type="danger" size="mini" @click="handleAudit(scope.row, false)">驳回</el-button>
            </template>
            <el-button
                v-else-if="!scope.row.logisticsStatus || scope.row.logisticsStatus === '待发货'"
                type="primary" size="mini" @click="openShipDialog(scope.row)">
              去发货
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="tableData.length === 0" style="text-align: center; color: #999; padding: 40px;">
        暂无待处理的订单
      </div>
    </el-card>

    <el-dialog title="填写物流发货信息" :visible.sync="shipDialogVisible" width="400px">
      <el-form :model="shipForm" label-width="80px">
        <el-form-item label="快递公司">
          <el-select v-model="shipForm.courierCompany" placeholder="请选择承运方" style="width: 100%">
            <el-option label="顺丰速运" value="顺丰速运"></el-option>
            <el-option label="京东物流" value="京东物流"></el-option>
            <el-option label="中通快递" value="中通快递"></el-option>
            <el-option label="圆通速递" value="圆通速递"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="shipForm.trackingNumber" placeholder="请输入运单号"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="shipDialogVisible = false" size="small">取 消</el-button>
        <el-button type="primary" @click="submitShip" size="small">确 定 发 货</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
export default {
  data() {
    return {
      user: JSON.parse(localStorage.getItem("user")),
      tableData: [],
      loading: false,

      // 【新增】发货表单数据
      shipDialogVisible: false,
      shipForm: {
        orderId: '',
        courierCompany: '',
        trackingNumber: ''
      }
    }
  },
  filters: {
    formatDate(val) { return val ? val.replace('T', ' ').substring(0, 16) : '' }
  },
  created() {
    this.loadData();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        const res = await this.$http.get('/order/list/dispute?userId=' + this.user.id);
        if(res.data.code === 200) {
          this.tableData = res.data.data;
        }
      } finally {
        this.loading = false;
      }
    },
    async handleAudit(row, pass) {
      const tips = pass ? `确认同意退款吗？金额 ${row.amount} ETH` : '确认驳回该申请吗？';
      await this.$confirm(tips, '处理确认', { type: pass ? 'warning' : 'info' });

      // 【修改点 1】：追加 &userId=${this.user.id} 参数
      const res = await this.$http.post(`/order/audit?orderId=${row.id}&pass=${pass}&userId=${this.user.id}`);
      if(res.data.code === 200) {
        this.$message.success("处理成功");
        this.loadData();
      } else {
        this.$message.error(res.data.msg);
      }
    },

    // ================== 【新增】发货处理逻辑 ==================
    openShipDialog(row) {
      this.shipForm.orderId = row.id;
      this.shipForm.courierCompany = '';
      this.shipForm.trackingNumber = '';
      this.shipDialogVisible = true;
    },
    async submitShip() {
      if (!this.shipForm.courierCompany || !this.shipForm.trackingNumber) {
        return this.$message.warning("请填写完整的物流信息");
      }
      let params = new URLSearchParams();
      params.append('orderId', this.shipForm.orderId);
      params.append('courierCompany', this.shipForm.courierCompany);
      params.append('trackingNumber', this.shipForm.trackingNumber);
      // 【修改点 2】：追加 userId 参数传给后端验证身份
      params.append('userId', this.user.id);

      const res = await this.$http.post('/order/ship', params);
      if (res.data.code === 200) {
        this.$message.success("发货成功，链上状态已更新！");
        this.shipDialogVisible = false;
        this.loadData(); // 刷新列表
      } else {
        this.$message.error(res.data.msg);
      }
    }
  }
}
</script>

<style scoped>
.panel-header { margin-bottom: 20px; border-bottom: 1px solid #eee; padding-bottom: 15px; }
.panel-title { font-size: 18px; font-weight: bold; color: #333; }
</style>