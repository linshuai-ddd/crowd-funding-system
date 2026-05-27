<template>
  <div class="personal-container">
    <div class="nav-header">
      <div class="nav-left" @click="$router.push('/')" style="cursor: pointer">
        <span class="logo">🔥 众筹平台</span>
      </div>
      <div class="nav-right">
        <span class="welcome-text">个人中心</span>
        <el-button type="text" @click="$router.push('/')" style="color: #fff;">返回首页</el-button>
      </div>
    </div>

    <div class="main-body">
      <div class="sidebar">
        <div class="sidebar-title">我的</div>
        <el-menu
            :default-active="activeMenu"
            class="el-menu-vertical"
            router>
          <el-menu-item index="/personal/launch">
            <i class="el-icon-folder-opened"></i>
            <span slot="title">我的发起</span>
          </el-menu-item>
          <el-menu-item index="/personal/order">
            <i class="el-icon-tickets"></i>
            <span slot="title">我的订单</span>
          </el-menu-item>

          <el-menu-item index="/personal/social">
            <i class="el-icon-chat-dot-round"></i>
            <span slot="title">我的社交</span>
          </el-menu-item>

          <el-menu-item index="/personal/collection">
            <i class="el-icon-star-off"></i>
            <span slot="title">我的收藏</span>
          </el-menu-item>

          <el-menu-item index="/personal/handle">
            <i class="el-icon-warning-outline"></i>
            <span slot="title">订单处理</span>
          </el-menu-item>

          <el-menu-item index="/personal/setting">
            <i class="el-icon-setting"></i>
            <span slot="title">个人资料</span>
          </el-menu-item>
        </el-menu>
      </div>

      <div class="content-area">
        <router-view></router-view>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  computed: {
    activeMenu() {
      // 保持菜单高亮逻辑
      return this.$route.path;
    }
  }
}
</script>

<style scoped>
.personal-container { min-height: 100vh; background-color: #f4f5f7; }
.nav-header { height: 60px; background-color: #242f42; display: flex; justify-content: space-between; align-items: center; padding: 0 40px; color: #fff; }
.logo { font-size: 20px; font-weight: bold; color: #409EFF; }

.main-body { width: 1200px; margin: 30px auto; display: flex; min-height: 600px; }

/* 侧边栏样式 */
.sidebar { width: 220px; background: #fff; margin-right: 20px; border-radius: 4px; padding-bottom: 20px; }
.sidebar-title { padding: 20px; font-size: 16px; font-weight: bold; border-bottom: 1px solid #eee; }
.el-menu-vertical { border-right: none; }
.el-menu-item.is-active { color: #409EFF; background-color: #ecf5ff; border-right: 3px solid #409EFF; }

/* 内容区样式 */
.content-area { flex: 1; background: #fff; border-radius: 4px; padding: 30px; }
</style>