<template>
  <div>
    <div class="panel-header">
      <div class="panel-title">社交中心</div>
      <el-badge :value="requestList.length" :hidden="requestList.length === 0" class="item">
        <el-button type="success" size="small" icon="el-icon-plus" @click="dialogVisible = true">搜索用户 / 添加好友</el-button>
      </el-badge>
    </div>

    <el-card v-if="requestList.length > 0" shadow="hover" style="margin-bottom: 20px; background-color: #fdf6ec; border-color: #faecd8;">
      <div slot="header" style="color: #E6A23C; font-weight: bold;">
        <i class="el-icon-bell"></i> 新的好友申请
      </div>
      <div v-for="req in requestList" :key="req.id" class="request-item">
        <span><strong style="font-size: 15px;">{{ req.senderName }}</strong> 请求添加你为好友</span>
        <el-button type="primary" size="mini" @click="handleAccept(req.id)">同意</el-button>
      </div>
    </el-card>

    <el-tabs v-model="activeTab" type="card" @tab-click="handleTabClick">

      <el-tab-pane label="消息与聊天" name="chat">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="never" class="list-card">
              <div slot="header">通讯录 (我关注的)</div>
              <div v-if="followList.length === 0" class="empty-text">暂无关注</div>

              <div v-for="f in followList" :key="f.id"
                   class="user-item"
                   :class="{ active: currentFriend && currentFriend.id === f.id }"
                   @click="selectChatTarget(f)">
                <el-avatar :src="getImage(f.avatar)" icon="el-icon-user-solid" size="small"
                           @click.native.stop="toProfile(f.id)" style="cursor: pointer"></el-avatar>
                <span class="username">{{ f.username }}</span>
              </div>
            </el-card>
          </el-col>

          <el-col :span="18">
            <el-card shadow="never" class="chat-card">
              <div slot="header">
                <span v-if="currentFriend">
                  与 <span class="link-name" @click="toProfile(currentFriend.id)">{{ currentFriend.username }}</span> 聊天中
                </span>
                <span v-else>请选择左侧好友开始聊天</span>
              </div>

              <div class="msg-box" ref="msgBox">
                <div v-for="(msg, index) in msgHistory" :key="msg.id">
                  <div v-if="shouldShowTime(index)" class="chat-time-tip">
                    {{ formatTime(msg.createTime) }}
                  </div>

                  <div class="msg-row" :class="{ 'msg-me': msg.senderId === user.id }">
                    <el-avatar
                        v-if="msg.senderId !== user.id"
                        :src="getImage(currentFriend ? currentFriend.avatar : '')"
                        :size="36"
                        icon="el-icon-user-solid"
                        class="chat-avatar"
                        @click.native="toProfile(msg.senderId)">
                    </el-avatar>

                    <div class="msg-bubble">
                      <span v-if="msg.messageType !== 1">{{ msg.content }}</span>

                      <div v-else>
                        <div style="margin-bottom: 8px;">{{ msg.content }}</div>
                        <div class="share-card-mini" @click="toProjectDetail(msg.projectId)">
                          <i class="el-icon-link"></i> 点击查看众筹项目详情
                        </div>
                      </div>
                    </div>

                    <el-avatar
                        v-if="msg.senderId === user.id"
                        :src="getImage(user.avatar)"
                        :size="36"
                        icon="el-icon-user-solid"
                        class="chat-avatar"
                        style="margin-left: 10px; margin-right: 0;"
                        @click.native="toProfile(user.id)">
                    </el-avatar>
                  </div>
                </div>
              </div>

              <div style="margin-top: 20px; display: flex; gap: 10px;" v-if="currentFriend">
                <el-input v-model="inputMsg" placeholder="输入消息..." @keyup.enter.native="sendMsg"></el-input>
                <el-button type="primary" @click="sendMsg">发送</el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane label="我的关注" name="follows">
        <el-table :data="followList" style="width: 100%" empty-text="您还没有关注任何人">
          <el-table-column label="头像" width="80">
            <template slot-scope="scope">
              <el-avatar :src="getImage(scope.row.avatar)" icon="el-icon-user-solid" style="cursor:pointer" @click.native="toProfile(scope.row.id)"></el-avatar>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户名">
            <template slot-scope="scope"><span class="link-name" @click="toProfile(scope.row.id)">{{ scope.row.username }}</span></template>
          </el-table-column>
          <el-table-column prop="realName" label="真实姓名">
            <template slot-scope="scope">{{ scope.row.realName || '未实名' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button type="danger" size="mini" plain @click="handleUnfollow(scope.row)">取消关注</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="我的粉丝" name="fans">
        <el-table :data="fanList" style="width: 100%" empty-text="还没有人关注您">
          <el-table-column label="头像" width="80">
            <template slot-scope="scope">
              <el-avatar :src="getImage(scope.row.avatar)" icon="el-icon-user-solid" style="cursor:pointer" @click.native="toProfile(scope.row.id)"></el-avatar>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户名">
            <template slot-scope="scope"><span class="link-name" @click="toProfile(scope.row.id)">{{ scope.row.username }}</span></template>
          </el-table-column>
          <el-table-column label="状态" width="150">
            <template slot-scope="scope">
              <el-tag type="success" v-if="isMutual(scope.row.id)"><i class="el-icon-check"></i> 互相关注</el-tag>
              <el-tag type="info" v-else>粉丝</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button v-if="isMutual(scope.row.id)" type="danger" size="mini" plain @click="handleUnfollow(scope.row)">取消关注</el-button>
              <el-button v-else type="primary" size="mini" @click="handleFollowBack(scope.row)">回关</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="搜索用户 / 添加好友" :visible.sync="dialogVisible" width="400px">
      <el-input v-model="searchPhone" placeholder="请输入对方手机号" class="input-with-select">
        <el-button slot="append" icon="el-icon-search" @click="handleSearch"></el-button>
      </el-input>
      <div v-if="searchResult" class="search-result-box">
        <el-avatar :size="50" :src="getImage(searchResult.avatar)" icon="el-icon-user-solid" style="cursor:pointer" @click.native="toProfile(searchResult.id)"></el-avatar>
        <div class="name link-name" @click="toProfile(searchResult.id)">{{ searchResult.username }}</div>
        <div class="phone">手机号: {{ searchResult.phone }}</div>
        <div v-if="isMutual(searchResult.id) || isInFollowList(searchResult.id)">
          <el-button type="info" size="small" disabled>已关注</el-button>
        </div>
        <div v-else>
          <el-button type="primary" size="small" @click="handleSendRequest">发送好友申请</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      user: JSON.parse(localStorage.getItem("user")),
      activeTab: 'chat',
      followList: [],
      fanList: [],
      requestList: [],
      currentFriend: null,
      msgHistory: [],
      inputMsg: '',
      dialogVisible: false,
      searchPhone: '',
      searchResult: null
    }
  },
  created() {
    this.loadData();
  },
  watch: {
    '$route.query.chatWith': {
      async handler(val) {
        if(val) {
          const target = this.followList.find(f => String(f.id) === String(val));
          if(target) {
            this.selectChatTarget(target);
          } else {
            try {
              const res = await this.$http.get('/user/profile/' + val);
              if(res.data.code === 200) {
                this.currentFriend = res.data.data.user;
                this.loadHistory();
              }
            } catch (e) {
              console.error("加载陌生人失败", e);
            }
          }
        }
      }
    }
  },
  methods: {
    async loadData() {
      await this.loadFollows();
      await this.loadFans();
      await this.loadRequests();

      const chatWithId = this.$route.query.chatWith;
      if(chatWithId) {
        const target = this.followList.find(f => String(f.id) === String(chatWithId));
        if(target) {
          this.selectChatTarget(target);
        } else {
          const res = await this.$http.get('/user/profile/' + chatWithId);
          if(res.data.code === 200) {
            this.currentFriend = res.data.data.user;
            this.loadHistory();
          }
        }
      }
    },

    async loadFollows() {
      const res = await this.$http.get('/social/follows?userId=' + this.user.id);
      if(res.data.code === 200) this.followList = res.data.data;
    },
    async loadFans() {
      const res = await this.$http.get('/social/fans?userId=' + this.user.id);
      if(res.data.code === 200) this.fanList = res.data.data;
    },
    async loadRequests() {
      const res = await this.$http.get('/social/request/my?userId=' + this.user.id);
      if(res.data.code === 200) this.requestList = res.data.data;
    },
    isMutual(targetUserId) {
      return this.followList.some(u => String(u.id) === String(targetUserId));
    },
    isInFollowList(targetUserId) {
      return this.followList.some(u => String(u.id) === String(targetUserId));
    },
    async handleUnfollow(targetUser) {
      await this.$confirm(`确定要取消关注 ${targetUser.username} 吗?`, '提示', { type: 'warning' });
      const res = await this.$http.post('/social/follow', { userId: this.user.id, followId: targetUser.id });
      if(res.data.code === 200) {
        this.$message.success("已取消关注");
        this.loadData();
        if(this.currentFriend && this.currentFriend.id === targetUser.id) this.currentFriend = null;
      }
    },
    async handleFollowBack(targetUser) {
      const res = await this.$http.post('/social/follow', { userId: this.user.id, followId: targetUser.id });
      if(res.data.code === 200) {
        this.$message.success("关注成功！");
        this.loadData();
      }
    },
    async handleSearch() {
      if(!this.searchPhone) return this.$message.warning("请输入手机号");
      const res = await this.$http.get('/social/search/mobile?mobile=' + this.searchPhone);
      if(res.data.code === 200) this.searchResult = res.data.data;
      else { this.searchResult = null; this.$message.error(res.data.msg); }
    },
    async handleSendRequest() {
      if(!this.searchResult) return;
      const res = await this.$http.post('/social/request/send', { senderId: this.user.id, receiverId: this.searchResult.id });
      if(res.data.code === 200) { this.$message.success("申请已发送"); this.dialogVisible = false; }
      else this.$message.warning(res.data.msg);
    },
    async handleAccept(requestId) {
      const res = await this.$http.post('/social/request/accept?requestId=' + requestId);
      if(res.data.code === 200) { this.$message.success("已添加"); this.loadData(); }
    },
    selectChatTarget(f) {
      this.currentFriend = f;
      this.loadHistory();
    },
    async loadHistory() {
      if(!this.currentFriend) return;
      const res = await this.$http.get('/social/msg/history', {
        params: { userId: this.user.id, friendId: this.currentFriend.id }
      });
      if(res.data.code === 200) {
        this.msgHistory = res.data.data;
        this.$nextTick(() => { if(this.$refs.msgBox) this.$refs.msgBox.scrollTop = this.$refs.msgBox.scrollHeight; });
      }
    },
    async sendMsg() {
      if(!this.inputMsg) return;
      const res = await this.$http.post('/social/msg/send', {
        senderId: this.user.id, receiverId: this.currentFriend.id, content: this.inputMsg
      });
      if(res.data.code === 200) { this.inputMsg = ''; this.loadHistory(); }
      else this.$message.error(res.data.msg);
    },

    // 【新增】路由跳转到项目详情页
    toProjectDetail(projectId) {
      if(projectId) {
        this.$router.push('/project/detail/' + projectId);
      }
    },

    toProfile(userId) { this.$router.push('/user/' + userId); },
    handleTabClick(tab) {
      if(tab.name === 'chat') {
        this.$nextTick(() => { if(this.$refs.msgBox) this.$refs.msgBox.scrollTop = this.$refs.msgBox.scrollHeight; });
      }
    },
    getImage(path) { return path ? '/api' + path : ''; },
    formatTime(timeStr) {
      if(!timeStr) return '';
      const date = new Date(timeStr);
      const now = new Date();
      const z = (n) => n.toString().padStart(2, '0');
      const timePart = `${z(date.getHours())}:${z(date.getMinutes())}`;
      if (date.toDateString() === now.toDateString()) return timePart;
      return `${date.getMonth() + 1}-${date.getDate()} ${timePart}`;
    },
    shouldShowTime(index) {
      if (index === 0) return true;
      const current = new Date(this.msgHistory[index].createTime).getTime();
      const prev = new Date(this.msgHistory[index - 1].createTime).getTime();
      return (current - prev) > 5 * 60 * 1000;
    }
  }
}
</script>

<style scoped>
.panel-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.panel-title { font-size: 18px; font-weight: bold; }
.list-card { height: 500px; overflow-y: auto; }
.chat-card { height: 500px; display: flex; flex-direction: column; }
.msg-box { flex: 1; overflow-y: auto; border: 1px solid #eee; padding: 20px; background: #fafafa; margin-bottom: 10px; }
.msg-row { display: flex; margin-bottom: 15px; align-items: flex-start; }
.msg-me { justify-content: flex-end; }
.msg-bubble { max-width: 70%; padding: 10px 15px; border-radius: 8px; background: #fff; border: 1px solid #ddd; font-size: 14px; line-height: 1.5; word-break: break-all; }
.msg-me .msg-bubble { background: #95ec69; border-color: #95ec69; }
.chat-avatar { cursor: pointer; margin-right: 10px; }
.chat-time-tip { text-align: center; color: #999; font-size: 12px; margin: 15px 0 10px; }
.user-item { padding: 10px; cursor: pointer; display: flex; align-items: center; border-bottom: 1px solid #f0f0f0; }
.user-item:hover { background: #f5f7fa; }
.user-item.active { background: #e6f7ff; border-right: 3px solid #1890ff; }
.username { margin-left: 10px; font-weight: 500; }
.empty-text { color: #999; text-align: center; padding: 20px; }
.search-result-box { margin-top: 20px; text-align: center; border: 1px solid #eee; padding: 20px; border-radius: 4px; }
.search-result-box .name { font-weight: bold; margin: 10px 0; font-size: 16px; }
.search-result-box .phone { color: #999; font-size: 12px; margin-bottom: 15px; }
.request-item { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px dashed #eee; }
.request-item:last-child { border-bottom: none; }
.link-name { cursor: pointer; transition: color 0.2s; }
.link-name:hover { color: #409EFF; text-decoration: underline; }

/* 【新增】分享卡片的样式 */
.share-card-mini {
  background: #fdf6ec;
  border: 1px solid #faecd8;
  color: #e6a23c;
  padding: 8px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  text-align: center;
  transition: all 0.2s;
}
.share-card-mini:hover {
  background: #faecd8;
  color: #cf9236;
}
.msg-me .share-card-mini {
  background: #fff;
  border-color: #ddd;
  color: #333;
}
.msg-me .share-card-mini:hover {
  background: #f5f5f5;
}
</style>