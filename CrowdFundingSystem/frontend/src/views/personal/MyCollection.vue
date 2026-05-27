<template>
  <div>
    <div class="panel-header">
      <div class="panel-title">我的喜欢与收藏</div>
    </div>

    <el-card shadow="never">
      <el-tabs v-model="activeTab">

        <el-tab-pane label="我的收藏 (Favorites)" name="favorites">
          <div v-if="favoritedProjects.length > 0" class="project-grid">
            <div v-for="p in favoritedProjects" :key="p.id" class="p-card" @click="$router.push('/project/detail/'+p.id)">
              <img :src="getImage(p.headerImage)" class="cover">
              <div class="p-info">
                <div class="p-title">{{ p.projectName }}</div>
                <div class="p-meta">
                  <el-tag size="mini" type="warning">已收藏</el-tag>
                  <span class="status">{{ statusText(p.status) }}</span>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="empty-text">暂无收藏的项目</div>
        </el-tab-pane>

        <el-tab-pane label="我的点赞 (Likes)" name="likes">
          <div v-if="likedProjects.length > 0" class="project-grid">
            <div v-for="p in likedProjects" :key="p.id" class="p-card" @click="$router.push('/project/detail/'+p.id)">
              <img :src="getImage(p.headerImage)" class="cover">
              <div class="p-info">
                <div class="p-title">{{ p.projectName }}</div>
                <div class="p-meta">
                  <el-tag size="mini" type="danger">已点赞</el-tag>
                  <span class="status">{{ statusText(p.status) }}</span>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="empty-text">暂无点赞的项目</div>
        </el-tab-pane>

      </el-tabs>
    </el-card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      user: JSON.parse(localStorage.getItem("user")),
      activeTab: 'favorites',
      likedProjects: [],
      favoritedProjects: []
    }
  },
  created() {
    this.loadData();
  },
  methods: {
    async loadData() {
      // 复用之前的聚合接口，查询自己的数据
      const res = await this.$http.get('/user/profile/' + this.user.id);
      if(res.data.code === 200) {
        this.likedProjects = res.data.data.likedProjects || [];
        this.favoritedProjects = res.data.data.favoritedProjects || [];
      }
    },
    getImage(path) { return path ? '/api' + path : ''; },
    statusText(s) { const map={0:'审核中',1:'众筹中',2:'成功',3:'失败'}; return map[s] || ''; }
  }
}
</script>

<style scoped>
.panel-header { margin-bottom: 20px; border-bottom: 1px solid #eee; padding-bottom: 15px; }
.panel-title { font-size: 18px; font-weight: bold; color: #333; }

.project-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.p-card { border: 1px solid #eee; border-radius: 4px; overflow: hidden; cursor: pointer; transition: all 0.3s; }
.p-card:hover { transform: translateY(-5px); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.cover { width: 100%; height: 120px; object-fit: cover; }
.p-info { padding: 10px; }
.p-title { font-size: 14px; font-weight: bold; margin-bottom: 8px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.p-meta { display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: #999; }
.empty-text { text-align: center; color: #999; padding: 40px; }
</style>