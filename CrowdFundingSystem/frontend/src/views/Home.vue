<template>
  <div class="home-container">

    <div class="top-navbar">
      <div class="nav-content">
        <div class="left-section">
          <div class="logo" @click="resetHome">
            <i class="el-icon-s-opportunity" style="color: #409EFF; font-size: 28px; margin-right: 5px;"></i>
            <span>众筹平台</span>
          </div>
          <div class="nav-links">
            <span :class="{active: currentCategory === 'all'}" @click="switchCategory('all')">首页</span>
            <span :class="{active: currentCategory === '公益众筹'}" @click="switchCategory('公益众筹')">公益众筹</span>
            <span :class="{active: currentCategory === '科技'}" @click="switchCategory('科技')">科技众筹</span>
            <span :class="{active: currentCategory === '农业'}" @click="switchCategory('农业')">农业扶贫</span>
          </div>
        </div>

        <div class="search-section">
          <el-input placeholder="搜索感兴趣的项目" v-model="keyword" class="search-input" size="small" @keyup.enter.native="handleSearch">
            <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
          </el-input>
        </div>

        <div class="right-section">
          <el-button type="primary" size="small" round @click="$router.push('/start')">发起众筹</el-button>
          <div class="user-area" v-if="user">
            <el-dropdown @command="handleCommand">
              <span class="el-dropdown-link">
                <el-avatar :size="30" :src="getImage(user.avatar)" style="vertical-align: middle"></el-avatar>
                <span style="margin-left: 5px">{{ user.username }}</span>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="center">个人中心</el-dropdown-item>
                <el-dropdown-item command="admin" divided v-if="user.role === 'admin'">后台管理</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
          <div class="user-area" v-else>
            <span class="login-link" @click="$router.push('/login')">登录 / 注册</span>
          </div>
        </div>
      </div>
    </div>

    <div class="banner-wrapper">
      <el-carousel height="400px" :interval="4000" arrow="hover">
        <el-carousel-item v-for="item in banners" :key="item.id">
          <div
              class="carousel-item-box"
              @click="handleBannerClick(item.link)"
              :class="{'is-clickable': item.link}">
            <img :src="getImage(item.imageUrl)" class="banner-img">
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <div class="main-wrapper">
      <div class="section-header">
        <div class="main-title">热门推荐</div>
        <div class="sub-tags">
          <span v-for="cat in categories" :key="cat" :class="{ active: currentCategory === cat }" @click="switchCategory(cat)">
            {{ cat }}
          </span>
        </div>
      </div>

      <el-carousel :interval="4000" type="card" height="300px" class="hot-carousel">
        <el-carousel-item v-for="item in hotProjects" :key="item.id">
          <div class="hot-card" @click="toDetail(item.id)">
            <img :src="getImage(item.headerImage)" class="hot-img">
            <div class="hot-info">
              <h3>{{ item.projectName }}</h3>
              <p>{{ item.projectDescription }}</p>
            </div>
            <div class="hot-tag">HOT</div>
          </div>
        </el-carousel-item>
      </el-carousel>

      <div class="section-header" style="margin-top: 40px;">
        <div class="main-title">
          {{ currentCategory === 'all' ? '最新上线' : currentCategory + '精选' }}
        </div>
        <div class="more-link" @click="switchCategory('all')">查看全部 ></div>
      </div>

      <div v-if="projectList.length === 0" style="text-align: center; color: #999; padding: 50px;">
        该分类下暂无项目
      </div>

      <el-row :gutter="20" class="project-grid">
        <el-col :span="6" v-for="item in projectList" :key="item.id" style="margin-bottom: 20px;">
          <el-card shadow="hover" :body-style="{ padding: '0px' }" class="project-card" @click.native="toDetail(item.id)">
            <div class="img-box">
              <img :src="getImage(item.headerImage)" class="image">
              <div class="status-badge" :class="'status-'+item.status">
                {{ statusText(item.status) }}
              </div>
            </div>
            <div class="p-content">
              <div class="p-title">{{ item.projectName }}</div>
              <div class="p-desc">{{ item.projectDescription }}</div>
              <div class="p-progress">
                <el-progress :percentage="calcPercent(item)" :show-text="false" :stroke-width="6"></el-progress>
              </div>
              <div class="p-data">
                <div>
                  <div class="num">{{ item.supportCount }}</div>
                  <div class="label">支持人数</div>
                </div>
                <div style="text-align: right">
                  <div class="num">¥{{ item.currentAmount }}</div>
                  <div class="label">已筹金额</div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="footer">
      <div class="footer-content">
        <p>© 2026 众筹平台版权所有 | 帮助中心 | 意见反馈 | 关于我们</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      user: JSON.parse(localStorage.getItem("user")),
      keyword: '',
      banners: [],
      hotProjects: [],
      projectList: [],
      categories: ['公益众筹', '科技', '设计', '农业', '文化', '艺术', '出版', '娱乐', '其他'],
      currentCategory: 'all'
    }
  },
  created() {
    this.loadBanners();
    this.loadData();
  },
  methods: {
    async loadBanners() {
      try {
        const res = await this.$http.get('/banner/list');
        if (res.data.code === 200) {
          this.banners = res.data.data;
        }
      } catch (error) {
        console.error("加载轮播图失败", error);
      }
    },

    handleBannerClick(link) {
      if (!link) return;

      if (link.startsWith('http://') || link.startsWith('https://')) {
        window.open(link, '_blank');
        return;
      }

      let targetPath = link;
      if (!targetPath.startsWith('/')) {
        targetPath = '/' + targetPath;
      }

      this.$router.push(targetPath).catch(err => {
        console.warn("路由跳转异常:", err);
        if (err.name === 'NavigationDuplicated') return;

        this.$message.error("该页面路径不存在，请检查后台配置！");
        this.$router.push('/');
      });
    },

    async loadData() {
      const resHot = await this.$http.get('/project/list/hot');
      if(resHot.data.code === 200) this.hotProjects = resHot.data.data;
      this.fetchList();
    },
    async fetchList() {
      const resList = await this.$http.get('/project/list', { params: { type: this.currentCategory } });
      if(resList.data.code === 200) this.projectList = resList.data.data;
    },
    switchCategory(cat) {
      this.currentCategory = cat;
      this.keyword = '';
      this.fetchList();
    },
    resetHome() {
      this.currentCategory = 'all';
      this.keyword = '';
      this.fetchList();
    },
    async handleSearch() {
      if(!this.keyword) {
        this.currentCategory = 'all';
        return this.fetchList();
      }
      const res = await this.$http.get('/project/search?keyword=' + this.keyword);
      if(res.data.code === 200) {
        this.projectList = res.data.data;
        this.currentCategory = '';
      }
    },
    toDetail(id) { this.$router.push('/project/detail/' + id); },
    handleCommand(cmd) {
      if(cmd === 'center') this.$router.push('/personal');
      if(cmd === 'admin') this.$router.push('/admin');
      if(cmd === 'logout') {
        localStorage.removeItem("user");
        this.user = null;
        this.$router.push('/login');
      }
    },
    getImage(path) {
      if(!path) return 'https://via.placeholder.com/400x300?text=Project';
      if(path.startsWith('http')) return path;
      return '/api' + path;
    },
    calcPercent(item) {
      if(!item.money) return 0;
      let p = (item.currentAmount / item.money) * 100;
      return p > 100 ? 100 : Number(p.toFixed(0));
    },
    statusText(s) {
      const map = {0:'审核中', 1:'众筹中', 2:'众筹成功', 3:'失败'};
      return map[s];
    }
  }
}
</script>

<style scoped>
.home-container { background-color: #f9f9f9; min-height: 100vh; font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif; }
.top-navbar { height: 60px; background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.05); position: sticky; top: 0; z-index: 999; }
.nav-content { width: 1200px; margin: 0 auto; height: 100%; display: flex; align-items: center; justify-content: space-between; }
.left-section { display: flex; align-items: center; }
.logo { font-size: 22px; font-weight: bold; color: #333; display: flex; align-items: center; margin-right: 40px; cursor: pointer; }
.nav-links span { margin-right: 25px; font-size: 16px; cursor: pointer; color: #666; transition: 0.3s; }
.nav-links span:hover, .nav-links span.active { color: #409EFF; font-weight: 500; }
.search-section { flex: 1; max-width: 400px; }
.right-section { display: flex; align-items: center; gap: 20px; }
.login-link { cursor: pointer; color: #666; font-size: 14px; }
.login-link:hover { color: #409EFF; }
.el-dropdown-link { cursor: pointer; display: flex; align-items: center; }

/* ================= 【核心修改】：轮播图完美展示样式 ================= */
/* 统一使用柔和的浅灰白底色，与大多白底商品图无缝融合 */
.banner-wrapper { width: 100%; overflow: hidden; background: #f5f7fa; }
/* 采用 flex 布局，确保图片永远居中对齐 */
.carousel-item-box { width: 100%; height: 100%; transition: opacity 0.3s; display: flex; justify-content: center; align-items: center; }
.carousel-item-box.is-clickable { cursor: pointer; }
.carousel-item-box.is-clickable:hover { opacity: 0.95; }
/* object-fit: contain 保证任何比例的图片都能100%完整展示，绝不裁剪！ */
.banner-img { width: 100%; height: 100%; object-fit: contain; display: block; }
/* ================================================ */

.main-wrapper { width: 1200px; margin: 30px auto; }
.section-header { text-align: center; margin-bottom: 30px; position: relative; }
.main-title { font-size: 28px; font-weight: normal; color: #333; margin-bottom: 15px; letter-spacing: 2px; }
.sub-tags { color: #999; font-size: 14px; display: flex; justify-content: center; gap: 15px; flex-wrap: wrap; max-width: 900px; margin: 0 auto; }
.sub-tags span { cursor: pointer; padding: 4px 12px; border-radius: 20px; transition: all 0.3s; background: #fff; border: 1px solid transparent; }
.sub-tags span:hover { color: #409EFF; border-color: #c6e2ff; }
.sub-tags span.active { background-color: #409EFF; color: #fff; border-color: #409EFF; box-shadow: 0 2px 6px rgba(64,158,255,0.3); }
.more-link { position: absolute; right: 0; top: 10px; color: #999; cursor: pointer; font-size: 14px; }
.more-link:hover { color: #409EFF; }
.hot-carousel { margin-bottom: 50px; }
.hot-card { width: 100%; height: 100%; background: #fff; border-radius: 8px; overflow: hidden; position: relative; box-shadow: 0 4px 12px rgba(0,0,0,0.1); cursor: pointer; }
.hot-img { width: 100%; height: 200px; object-fit: cover; }
.hot-info { padding: 15px; }
.hot-info h3 { margin: 0 0 10px 0; font-size: 18px; color: #333; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.hot-info p { margin: 0; color: #888; font-size: 13px; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; }
.hot-tag { position: absolute; top: 10px; right: 10px; background: #F56C6C; color: #fff; padding: 2px 8px; font-size: 12px; border-radius: 4px; }
.project-card { border: none; transition: transform 0.3s, box-shadow 0.3s; cursor: pointer; border-radius: 8px; overflow: hidden; }
.project-card:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1); }
.img-box { position: relative; height: 180px; overflow: hidden; }
.image { width: 100%; height: 100%; object-fit: cover; transition: transform 0.5s; }
.project-card:hover .image { transform: scale(1.05); }
.status-badge { position: absolute; top: 10px; left: 10px; padding: 4px 8px; border-radius: 4px; font-size: 12px; color: #fff; }
.status-1 { background: #67C23A; }
.status-2 { background: #409EFF; }
.status-0, .status-3 { background: #909399; }
.p-content { padding: 15px; }
.p-title { font-size: 16px; font-weight: bold; color: #333; margin-bottom: 8px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.p-desc { font-size: 12px; color: #999; height: 36px; line-height: 18px; overflow: hidden; margin-bottom: 15px; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; }
.p-progress { margin-bottom: 15px; }
.p-data { display: flex; justify-content: space-between; font-size: 12px; }
.p-data .num { font-size: 16px; font-weight: bold; color: #333; margin-bottom: 2px; }
.p-data .label { color: #999; }
.footer { background: #333; color: #999; padding: 30px 0; text-align: center; margin-top: 50px; font-size: 14px; }
</style>