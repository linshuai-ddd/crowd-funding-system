<template>
  <div>
    <div class="panel-title">个人资料设置</div>

    <el-card shadow="never" style="width: 650px; margin-bottom: 20px;">
      <div slot="header">
        <span>基本信息与社交名片</span>
      </div>
      <el-form :model="form" label-width="100px">

        <el-form-item label="用户头像">
          <el-upload
              class="avatar-uploader"
              action="/api/file/upload"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload">
            <img v-if="form.avatar" :src="getImage(form.avatar)" class="avatar">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
          <div class="tip-text">支持 JPG/PNG 格式，点击可更换头像</div>
        </el-form-item>

        <el-form-item label="用户ID">
          <el-input v-model="form.id" disabled></el-input>
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" maxlength="20"></el-input>
        </el-form-item>

        <el-form-item label="个人简介">
          <el-input
              type="textarea"
              :rows="3"
              v-model="form.bio"
              placeholder="介绍一下你自己，或者你对区块链的想法..."
              maxlength="100" show-word-limit>
          </el-input>
        </el-form-item>

        <el-form-item label="Web3钱包">
          <el-input v-model="form.walletAddress" placeholder="请输入您的 Web3 钱包地址 (0x...)">
            <template slot="prepend"><i class="el-icon-lock"></i></template>
            <el-button slot="append" icon="el-icon-copy-document" @click="copyAddress">复制</el-button>
          </el-input>
          <div class="tip-text warning-text">该地址作为您的唯一链上身份标识，请务必核对正确。</div>
        </el-form-item>

        <el-form-item label="角色权限">
          <el-tag :type="form.role === 'admin' ? 'danger' : 'success'">
            {{ form.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleUpdateInfo" :loading="loading">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="width: 650px;">
      <div slot="header">
        <span>安全设置</span>
      </div>
      <el-form label-width="100px">
        <el-form-item label="登录密码">
          <el-button type="warning" plain @click="dialogVisible = true">修改密码</el-button>
          <span class="tips">建议定期更换密码以保障账号安全</span>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog title="修改密码" :visible.sync="dialogVisible" width="400px">
      <el-form :model="pwdForm" :rules="rules" ref="pwdForm" label-width="80px">
        <el-form-item label="原密码" prop="oldPwd">
          <el-input type="password" v-model="pwdForm.oldPwd" show-password></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPwd">
          <el-input type="password" v-model="pwdForm.newPwd" show-password></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPwd">
          <el-input type="password" v-model="pwdForm.confirmPwd" show-password></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitPassword">确 定</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
export default {
  data() {
    // 密码二次确认校验规则
    const validatePass2 = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入密码'));
      } else if (value !== this.pwdForm.newPwd) {
        callback(new Error('两次输入密码不一致!'));
      } else {
        callback();
      }
    };

    return {
      loading: false,
      dialogVisible: false,
      // 基本信息表单 (包含了 avatar, bio, walletAddress)
      form: {
        id: '',
        username: '',
        role: '',
        avatar: '',
        bio: '',
        walletAddress: ''
      },
      // 密码表单
      pwdForm: {
        oldPwd: '',
        newPwd: '',
        confirmPwd: ''
      },
      // 表单验证规则
      rules: {
        oldPwd: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPwd: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
        confirmPwd: [{ validator: validatePass2, trigger: 'blur' }]
      }
    }
  },
  created() {
    this.refreshUser();
  },
  methods: {
    refreshUser() {
      const userStr = localStorage.getItem("user");
      if (userStr) {
        const user = JSON.parse(userStr);
        this.form.id = user.id;
        this.form.username = user.username;
        this.form.role = user.role;
        // 加载新增的属性
        this.form.avatar = user.avatar || '';
        this.form.bio = user.bio || '';
        this.form.walletAddress = user.walletAddress || '';
      }
    },

    // --- 图片加载与复制功能 ---
    getImage(path) {
      return path ? '/api' + path : '';
    },
    copyAddress() {
      if (!this.form.walletAddress) {
        return this.$message.warning('当前无有效地址可复制');
      }
      navigator.clipboard.writeText(this.form.walletAddress).then(() => {
        this.$message.success('钱包地址已复制到剪贴板');
      });
    },

    // --- 头像上传逻辑 ---
    handleAvatarSuccess(res) {
      if (res.code === 200) {
        this.form.avatar = res.data;
        this.$message.success('头像上传成功！');
      } else {
        this.$message.error('上传失败');
      }
    },
    beforeAvatarUpload(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png';
      const isLt2M = file.size / 1024 / 1024 < 2;
      if (!isImage) this.$message.error('头像只能是 JPG/PNG 格式!');
      if (!isLt2M) this.$message.error('头像大小不能超过 2MB!');
      return isImage && isLt2M;
    },

    // 1. 更新基本信息
    async handleUpdateInfo() {
      if (!this.form.username) return this.$message.warning("用户名不能为空");

      this.loading = true;
      try {
        const res = await this.$http.post('/user/update', this.form);

        if (res.data.code === 200) {
          this.$message.success("保存成功！");
          // 将最新的数据同步到本地缓存
          const newUser = res.data.data;
          localStorage.setItem("user", JSON.stringify(newUser));
          this.form = newUser;
          location.reload(); // 刷新页面状态
        } else {
          this.$message.error(res.data.msg);
        }
      } catch (e) {
        this.$message.error("请求失败");
      } finally {
        this.loading = false;
      }
    },

    // 2. 提交修改密码
    submitPassword() {
      this.$refs.pwdForm.validate(async (valid) => {
        if (valid) {
          try {
            const params = new URLSearchParams();
            params.append('userId', this.form.id);
            params.append('oldPwd', this.pwdForm.oldPwd);
            params.append('newPwd', this.pwdForm.newPwd);

            const res = await this.$http.post('/user/password', params);

            if (res.data.code === 200) {
              this.$message.success("密码修改成功，请重新登录！");
              this.dialogVisible = false;

              localStorage.removeItem("user");
              setTimeout(() => {
                this.$router.push('/login');
              }, 1000);
            } else {
              this.$message.error(res.data.msg);
            }
          } catch (e) {
            this.$message.error("系统错误");
          }
        } else {
          return false;
        }
      });
    }
  }
}
</script>

<style scoped>
.panel-title { font-size: 18px; font-weight: bold; margin-bottom: 20px; }
.tips { font-size: 12px; color: #999; margin-left: 10px; }

/* 提示文字 */
.tip-text { font-size: 12px; color: #909399; line-height: 1.5; margin-top: 5px; }
.warning-text { color: #E6A23C; }

/* 头像上传样式 */
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}
.avatar-uploader .el-upload:hover { border-color: #409EFF; }
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
  background: #fbfdff;
}
.avatar { width: 100px; height: 100px; display: block; object-fit: cover; }
</style>