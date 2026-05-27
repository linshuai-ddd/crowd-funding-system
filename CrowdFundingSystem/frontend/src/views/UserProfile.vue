<template>
  <div class="profile-page">
    <el-button class="back-btn" icon="el-icon-arrow-left" circle @click="$router.go(-1)"></el-button>

    <div class="profile-header">
      <div class="user-info-box">
        <el-avatar :size="100" :src="getImage(userInfo.avatar)" icon="el-icon-user-solid" class="avatar"></el-avatar>
        <h2 class="nickname">{{ userInfo.username }}</h2>
        <p class="bio">{{ userInfo.bio || '这个人很懒，什么都没写' }}</p>
        <div class="stats">
          <span class="num">{{ stats.followCount }}</span> <span class="label">关注</span>
          <span class="divider">|</span>
          <span class="num">{{ stats.fanCount }}</span> <span class="label">粉丝</span>
        </div>

        <div class="actions">
          <template v-if="!isMe">
            <el-button type="primary" size="medium" icon="el-icon-plus" @click="handleFollow">关注</el-button>
            <el-button type="info" size="medium" icon="el-icon-chat-dot-round" @click="handleChat">私信</el-button>
          </template>
          <template v-else>
            <el-button type="warning" plain size="medium" icon="el-icon-edit" @click="openEditDialog">编辑个性名片</el-button>
          </template>
        </div>
      </div>
    </div>

    <div class="content-body">
      <el-tabs v-model="activeTab" stretch>
        <el-tab-pane label="作品 (Projects)" name="works">
          <div class="project-grid" v-if="projects.length > 0">
            <div v-for="p in projects" :key="p.id" class="p-card" @click="$router.push('/project/detail/'+p.id)">
              <img :src="getImage(p.headerImage)" class="cover">
              <div class="p-title">{{ p.projectName }}</div>
              <div class="p-status">{{ statusText(p.status) }}</div>
            </div>
          </div>
          <div v-else class="empty">暂无发布作品</div>
        </el-tab-pane>

        <el-tab-pane label="点赞 (Likes)" name="likes">
          <div class="project-grid" v-if="likedProjects.length > 0">
            <div v-for="p in likedProjects" :key="p.id" class="p-card" @click="$router.push('/project/detail/'+p.id)">
              <img :src="getImage(p.headerImage)" class="cover">
              <div class="p-title">{{ p.projectName }}</div>
              <div class="p-icon"><i class="el-icon-star-on" style="color:#F56C6C"></i></div>
            </div>
          </div>
          <div v-else class="empty">暂无点赞内容</div>
        </el-tab-pane>

        <el-tab-pane label="收藏 (Favorites)" name="favorites">
          <div class="project-grid" v-if="favoritedProjects.length > 0">
            <div v-for="p in favoritedProjects" :key="p.id" class="p-card" @click="$router.push('/project/detail/'+p.id)">
              <img :src="getImage(p.headerImage)" class="cover">
              <div class="p-title">{{ p.projectName }}</div>
              <div class="p-icon"><i class="el-icon-star-on" style="color:#E6A23C"></i></div>
            </div>
          </div>
          <div v-else class="empty">暂无收藏内容</div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog title="编辑个性化社交名片" :visible.sync="editDialogVisible" width="500px" append-to-body>
      <div class="avatar-section">
        <el-upload
            class="avatar-uploader"
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload">
          <img v-if="userForm.avatar" :src="getImage(userForm.avatar)" class="edit-avatar">
          <i v-else class="el-icon-camera avatar-uploader-icon"></i>
        </el-upload>
        <div class="avatar-tip">点击修改头像</div>
      </div>

      <el-form label-position="top" :model="userForm" :rules="rules" ref="userForm" style="margin-top: 20px;">
        <el-form-item label="个性昵称" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入您的昵称" maxlength="20" show-word-limit></el-input>
        </el-form-item>

        <el-form-item label="Web3 钱包地址 (身份锚定)" prop="walletAddress">
          <el-input v-model="userForm.walletAddress" disabled placeholder="系统未检测到钱包地址">
            <template slot="prepend"><i class="el-icon-lock"></i></template>
            <el-button slot="append" icon="el-icon-copy-document" @click="copyAddress">复制</el-button>
          </el-input>
          <div style="font-size: 12px; color: #E6A23C; margin-top: 5px; line-height: 1.2;">
            该地址作为您的唯一链上身份标识，绑定后不可修改。
          </div>
        </el-form-item>

        <el-form-item label="个人简介" prop="bio">
          <el-input
              type="textarea"
              :rows="3"
              v-model="userForm.bio"
              placeholder="介绍一下你自己，或者你对区块链的想法..."
              maxlength="100"
              show-word-limit>
          </el-input>
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button @click="editDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveProfile" :loading="isSaving">保存修改</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
export default {
  data() {
    return {
      userInfo: {},
      stats: { followCount: 0, fanCount: 0 },
      projects: [],
      likedProjects: [],
      favoritedProjects: [],
      activeTab: 'works',
      isMe: false,

      // 【新增】编辑资料相关数据
      editDialogVisible: false,
      isSaving: false,
      userForm: {
        id: '',
        avatar: '',
        username: '',
        walletAddress: '',
        bio: ''
      },
      rules: {
        username: [
          { required: true, message: '昵称不能为空', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.loadData();
  },
  methods: {
    async loadData() {
      const targetId = this.$route.params.id;
      const currentUser = JSON.parse(localStorage.getItem("user"));
      if(currentUser) this.isMe = String(targetId) === String(currentUser.id);

      const res = await this.$http.get('/user/profile/' + targetId);
      if(res.data.code === 200) {
        const data = res.data.data;
        this.userInfo = data.user;
        this.stats.followCount = data.followCount;
        this.stats.fanCount = data.fanCount;
        this.projects = data.projects || [];
        this.likedProjects = data.likedProjects || [];
        this.favoritedProjects = data.favoritedProjects || [];
      }
    },

    // --- 【新增】名片编辑相关方法 ---
    openEditDialog() {
      // 从当前页面展示的数据中提取信息填入表单
      this.userForm.id = this.userInfo.id;
      this.userForm.avatar = this.userInfo.avatar;
      this.userForm.username = this.userInfo.username;
      this.userForm.bio = this.userInfo.bio;

      // 优先取后端的钱包地址，如果为空则去取本地登录时存的
      const currentUser = JSON.parse(localStorage.getItem("user"));
      this.userForm.walletAddress = this.userInfo.walletAddress || currentUser.walletAddress || '未绑定/请连接 MetaMask';

      this.editDialogVisible = true;
    },

    handleAvatarSuccess(res) {
      if (res.code === 200) {
        this.userForm.avatar = res.data;
        this.$message.success('头像上传成功');
      } else {
        this.$message.error('上传失败');
      }
    },

    beforeAvatarUpload(file) {
      const isJPG = file.type === 'image/jpeg' || file.type === 'image/png';
      const isLt2M = file.size / 1024 / 1024 < 2;
      if (!isJPG) this.$message.error('头像只能是 JPG/PNG 格式!');
      if (!isLt2M) this.$message.error('头像大小不能超过 2MB!');
      return isJPG && isLt2M;
    },

    async saveProfile() {
      this.$refs.userForm.validate(async (valid) => {
        if (valid) {
          this.isSaving = true;
          try {
            // 调用后端的更新接口
            const res = await this.$http.post('/user/update', this.userForm);
            if (res.data.code === 200) {
              this.$message.success('社交名片更新成功！');

              // 更新本地的 localStorage 数据，防止刷新后失效
              let currentUser = JSON.parse(localStorage.getItem("user"));
              Object.assign(currentUser, this.userForm);
              localStorage.setItem("user", JSON.stringify(currentUser));

              this.editDialogVisible = false;
              this.loadData(); // 重新加载当前页面数据以刷新头像和昵称
            } else {
              this.$message.error(res.data.msg);
            }
          } catch (error) {
            console.error(error);
            this.$message.error('网络请求失败');
          } finally {
            this.isSaving = false;
          }
        }
      });
    },

    copyAddress() {
      if (!this.userForm.walletAddress || this.userForm.walletAddress.includes('未绑定')) return;
      navigator.clipboard.writeText(this.userForm.walletAddress).then(() => {
        this.$message.success('钱包地址已复制到剪贴板');
      });
    },

    // --- 基础交互逻辑 ---
    async handleFollow() {
      const currentUser = JSON.parse(localStorage.getItem("user"));
      if(!currentUser) return this.$message.warning("请先登录");
      const res = await this.$http.post('/social/follow', { userId: currentUser.id, followId: this.userInfo.id });
      if(res.data.code === 200) { this.$message.success("操作成功"); this.loadData(); }
    },
    handleChat() {
      const currentUser = JSON.parse(localStorage.getItem("user"));
      if(!currentUser) return this.$message.warning("请先登录");
      this.$router.push({ path: '/personal/social', query: { chatWith: this.userInfo.id } });
    },
    getImage(path) { return path ? '/api' + path : ''; },
    statusText(s) { const map={0:'审核中',1:'众筹中',2:'成功',3:'失败'}; return map[s] || ''; }
  }
}
</script>

<style scoped>
.profile-page { background: #f5f7fa; min-height: 100vh; position: relative; }
.back-btn { position: absolute; top: 20px; left: 20px; z-index: 10; background: rgba(0,0,0,0.3); border: none; color: white; font-size: 20px; }
.back-btn:hover { background: rgba(0,0,0,0.6); }
.profile-header { background: #2d3a4b; color: white; padding: 40px 0; text-align: center; }
.user-info-box { position: relative; z-index: 2; }
.avatar { border: 4px solid rgba(255,255,255,0.3); margin-bottom: 10px; }
.nickname { margin: 10px 0; font-size: 24px; }
.bio { color: #ccc; font-size: 14px; margin-bottom: 20px; }
.stats { font-size: 16px; margin-bottom: 20px; }
.stats .num { font-weight: bold; font-size: 20px; margin: 0 5px; }
.stats .label { color: #aaa; font-size: 12px; }
.divider { margin: 0 15px; color: #555; }
.content-body { max-width: 800px; margin: 0 auto; background: white; min-height: 500px; margin-top: -20px; border-radius: 10px 10px 0 0; position: relative; z-index: 3; padding: 20px; }
.project-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 15px; }
.p-card { cursor: pointer; position: relative; aspect-ratio: 16/9; background: #eee; border-radius: 4px; overflow: hidden; }
.p-card .cover { width: 100%; height: 100%; object-fit: cover; transition: transform 0.3s; }
.p-card:hover .cover { transform: scale(1.1); }
.p-title { position: absolute; bottom: 0; left: 0; right: 0; background: rgba(0,0,0,0.6); color: white; padding: 8px; font-size: 13px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.p-status { position: absolute; top: 5px; right: 5px; background: rgba(0,0,0,0.5); color: #fff; padding: 2px 6px; font-size: 10px; border-radius: 2px; }
.p-icon { position: absolute; top: 5px; right: 5px; background: rgba(255,255,255,0.9); border-radius: 50%; width: 24px; height: 24px; text-align: center; line-height: 24px; font-size: 16px; }
.empty { text-align: center; padding: 50px; color: #999; }

/* --- 【新增】弹窗内头像上传样式 --- */
.avatar-section { display: flex; flex-direction: column; align-items: center; justify-content: center; }
.avatar-uploader .el-upload { border: 1px dashed #d9d9d9; border-radius: 50%; cursor: pointer; position: relative; overflow: hidden; transition: all 0.3s; }
.avatar-uploader .el-upload:hover { border-color: #409EFF; }
.avatar-uploader-icon { font-size: 28px; color: #8c939d; width: 100px; height: 100px; line-height: 100px; text-align: center; border: 1px dashed #c0c4cc; border-radius: 50%; background: #fafafa; }
.edit-avatar { width: 100px; height: 100px; border-radius: 50%; display: block; object-fit: cover; }
.avatar-tip { margin-top: 10px; font-size: 12px; color: #909399; }
</style>