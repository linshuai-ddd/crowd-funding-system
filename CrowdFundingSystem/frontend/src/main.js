import Vue from 'vue'
import App from './App.vue'
import router from './router'
import ElementUI from 'element-ui';
import 'element-ui/lib/theme-chalk/index.css';
import axios from 'axios';

Vue.config.productionTip = false

// 1. 使用 ElementUI
Vue.use(ElementUI);

// 2. 配置 Axios 全局默认值
// 这里的 /api 会触发 vue.config.js 里的代理，转发到后端 9090 端口
axios.defaults.baseURL = "/api";
Vue.prototype.$http = axios; // 挂载到原型，方便在组件里用 this.$http 使用

new Vue({
  router,
  render: h => h(App)
}).$mount('#app')