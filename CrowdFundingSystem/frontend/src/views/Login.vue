<template>
  <div class="login-container">

    <div class="brand-header">
      <div class="logo-box">
        <i class="el-icon-connection"></i>
      </div>
      <div class="title-box">
        <h1>众筹系统</h1>
        <p class="en-title">FUTURE CROWDFUNDING SYSTEM</p>
        <p class="subtitle">点亮创意，链动未来</p>
      </div>
    </div>

    <el-card class="login-card" :body-style="{ padding: '30px 40px' }">

      <div class="card-title">
        {{ isLogin ? '账户登录' : '账户注册' }}
      </div>

      <div v-if="isLogin" class="tab-wrapper">
        <el-tabs v-model="loginType" stretch @tab-click="handleTabClick">
          <el-tab-pane label="账号密码登录" name="account"></el-tab-pane>
          <el-tab-pane label="手机号登录" name="phone"></el-tab-pane>
        </el-tabs>
      </div>

      <el-form :model="form" ref="form" label-width="0" class="login-form">

        <el-form-item>
          <el-input
              v-model="form.username"
              :placeholder="loginPlaceholder"
              :prefix-icon="loginType === 'account' ? 'el-icon-user' : 'el-icon-mobile-phone'"
              size="large">
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-input
              type="password"
              v-model="form.password"
              placeholder="请输入密码"
              prefix-icon="el-icon-lock"
              show-password
              size="large"
              @keyup.enter.native="submit">
          </el-input>
        </el-form-item>

        <div v-if="!isLogin">
          <el-form-item>
            <el-input v-model="form.phone" placeholder="请输入手机号 (必填)" prefix-icon="el-icon-mobile-phone" size="large"></el-input>
          </el-form-item>
          <el-form-item>
            <el-input v-model="form.email" placeholder="请输入邮箱 (选填)" prefix-icon="el-icon-message" size="large"></el-input>
          </el-form-item>
        </div>

        <el-form-item v-if="isLogin">
          <el-row :gutter="15">
            <el-col :span="15">
              <el-input
                  v-model="form.captcha"
                  placeholder="请输入右侧验证码"
                  prefix-icon="el-icon-key"
                  size="large"
                  @keyup.enter.native="submit">
              </el-input>
            </el-col>
            <el-col :span="9">
              <div class="captcha-box">
                <img
                    :src="captchaUrl"
                    @click="refreshCaptcha"
                    title="看不清？点击刷新"
                    alt="验证码"
                />
              </div>
            </el-col>
          </el-row>
        </el-form-item>

        <el-form-item style="margin-top: 30px; margin-bottom: 15px;">
          <el-button type="primary" class="submit-btn" size="large" @click="submit" :loading="loading">
            {{ isLogin ? '立 即 登 录' : '立 即 注 册' }}
          </el-button>
        </el-form-item>

        <div class="card-footer">
          <template v-if="isLogin">
            <span class="text-link">忘记密码？</span>
            <span class="text-gray"> 还没有账户？ </span>
            <span class="text-link primary" @click="toggleMode">去注册</span>
          </template>
          <template v-else>
            <span class="text-gray">已有账户？ </span>
            <span class="text-link primary" @click="toggleMode">去登录</span>
          </template>
        </div>

      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      isLogin: true,
      loginType: 'account',
      loading: false,
      captchaUrl: '',
      form: {
        username: '',
        password: '',
        phone: '',
        email: '',
        captcha: '',
        uuid: ''
      }
    }
  },
  computed: {
    loginPlaceholder() {
      if (!this.isLogin) return '设置用户名';
      return this.loginType === 'account' ? '请输入用户名' : '请输入手机号';
    }
  },
  created() {
    this.refreshCaptcha();
  },
  methods: {
    toggleMode() {
      this.isLogin = !this.isLogin;
      this.form = { username: '', password: '', phone: '', email: '', captcha: '', uuid: '' };
      this.refreshCaptcha();
    },
    handleTabClick() {
      this.form.username = '';
      this.form.password = '';
    },
    refreshCaptcha() {
      this.form.uuid = new Date().getTime();
      this.captchaUrl = '/api/common/captcha?key=' + this.form.uuid;
    },
    async submit() {
      if(!this.form.username || !this.form.password) {
        return this.$message.warning("账号和密码不能为空");
      }
      if(this.isLogin) {
        if(!this.form.captcha) {
          return this.$message.warning("请输入验证码");
        }
      } else {
        if(!this.form.phone) {
          return this.$message.warning("注册时必须填写手机号");
        }
      }

      this.loading = true;
      const url = this.isLogin ? '/user/login' : '/user/register';

      try {
        const res = await this.$http.post(url, this.form);

        if (res.data.code === 200) {
          if (this.isLogin) {
            this.$message.success("登录成功");
            localStorage.setItem("user", JSON.stringify(res.data.data));
            const target = res.data.data.role === 'admin' ? '/admin' : '/';
            this.$router.push(target);
          } else {
            this.$message.success("注册成功，请登录");
            this.isLogin = true;
            this.refreshCaptcha();
          }
        } else {
          this.$message.error(res.data.msg);
          if(this.isLogin) this.refreshCaptcha();
        }
      } catch (e) {
        console.error(e);
        this.$message.error("连接服务器失败");
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped>
/* ================= 背景与大框架 ================= */
.login-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100vh;
  /* 深色科技蓝底色 */
  background-color: #1a2235;
  /* 增加一个径向渐变，模拟背景中心发光的效果 */
  background-image: radial-gradient(circle at 50% 30%, #2b3b5e 0%, #1a2235 50%, #0d111a 100%);

  /* 如果你有像图里一样的科技背景图片，取消下面这行注释并填入路径即可！ */
  /* background-image: url('../assets/login-bg.jpg'); */
  /* background-size: cover; */
  /* background-position: center; */
}

/* ================= 顶部 Logo 与系统名 ================= */
.brand-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  color: #ffffff;
  user-select: none;
}

.logo-box i {
  font-size: 56px;
  color: #409EFF;
  margin-right: 20px;
  /* 给 Logo 增加科技发光效果 */
  text-shadow: 0 0 15px rgba(64, 158, 255, 0.8);
}

.title-box {
  display: flex;
  flex-direction: column;
}

.title-box h1 {
  margin: 0;
  font-size: 32px;
  letter-spacing: 2px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.title-box .en-title {
  margin: 4px 0;
  font-size: 12px;
  color: #a0cfff;
  letter-spacing: 1px;
}

.title-box .subtitle {
  margin: 0;
  font-size: 14px;
  color: #dcdfe6;
  letter-spacing: 3px;
}

/* ================= 登录白色卡片 ================= */
.login-card {
  width: 440px;
  border: none;
  border-radius: 12px;
  /* 给白色卡片增加一圈弥散的蓝色阴影，和背景呼应 */
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3), 0 0 20px rgba(64, 158, 255, 0.1);
  background: rgba(255, 255, 255, 0.98);
}

.card-title {
  font-size: 22px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 25px;
}

/* Tab 切换下划线样式调整 */
.tab-wrapper {
  margin-bottom: 25px;
}
::v-deep .el-tabs__nav-wrap::after {
  height: 1px;
  background-color: #ebeef5;
}
::v-deep .el-tabs__item {
  font-size: 15px;
}

/* 验证码图片框 */
.captcha-box {
  width: 100%;
  height: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  box-sizing: border-box;
}
.captcha-box img {
  width: 100%;
  height: 100%;
  display: block;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  font-size: 16px;
  font-weight: bold;
  letter-spacing: 4px;
  border-radius: 6px;
  background: linear-gradient(90deg, #409EFF, #66b1ff);
  border: none;
  transition: all 0.3s;
}
.submit-btn:hover {
  background: linear-gradient(90deg, #66b1ff, #409EFF);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

/* ================= 底部链接 ================= */
.card-footer {
  text-align: center;
  font-size: 13px;
  margin-top: 10px;
}

.text-gray {
  color: #909399;
}

.text-link {
  color: #606266;
  cursor: pointer;
  transition: color 0.3s;
}

.text-link:hover {
  color: #409EFF;
}

.text-link.primary {
  color: #409EFF;
  font-weight: bold;
}
</style>