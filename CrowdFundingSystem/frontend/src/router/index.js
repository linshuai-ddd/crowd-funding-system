import Vue from 'vue'
import VueRouter from 'vue-router'

// 基础页面
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import StartProject from '../views/StartProject.vue'
import ProjectDetail from '../views/ProjectDetail.vue'
import UserProfile from '../views/UserProfile.vue'

// 后台管理页面
import Admin from '../views/Admin.vue'
import SystemOrder from '../views/SystemOrder.vue'

// 个人中心相关组件
import Personal from '../views/Personal.vue'
import MyLaunch from '../views/personal/MyLaunch.vue'
import MyOrder from '../views/personal/MyOrder.vue'
import MySetting from '../views/personal/MySetting.vue'
import MySocial from '../views/personal/MySocial.vue'
import OrderHandle from '../views/personal/OrderHandle.vue'
import MyCollection from '../views/personal/MyCollection.vue'

Vue.use(VueRouter)

const routes = [
    // 基础路由
    { path: '/', name: 'Home', component: Home },
    { path: '/login', name: 'Login', component: Login },
    { path: '/start', name: 'StartProject', component: StartProject, meta: { requireAuth: true } },

    // 【修改点】：给路由路径加上了 /project 前缀，解决跳转白屏问题
    { path: '/project/detail/:id', name: 'ProjectDetail', component: ProjectDetail },

    { path: '/user/:id', name: 'UserProfile', component: UserProfile },

    // 后台管理路由
    {
        path: '/admin',
        component: Admin,
        meta: { requireAdmin: true },
        redirect: '/admin/orders',
        children: [
            {
                path: 'orders',
                component: SystemOrder,
                meta: { requireAdmin: true }
            },
            {
                path: 'users',
                component: { render: h => h('div', '用户管理模块开发中...') },
                meta: { requireAdmin: true }
            },
            {
                path: 'projects',
                component: { render: h => h('div', '项目管理模块开发中...') },
                meta: { requireAdmin: true }
            }
        ]
    },

    // 个人中心路由
    {
        path: '/personal',
        component: Personal,
        meta: { requireAuth: true },
        redirect: '/personal/launch',
        children: [
            { path: 'launch', component: MyLaunch },
            { path: 'order', component: MyOrder },
            { path: 'setting', component: MySetting },
            { path: 'social', component: MySocial },
            { path: 'handle', component: OrderHandle },
            { path: 'collection', component: MyCollection }
        ]
    }
]

const router = new VueRouter({
    mode: 'history',
    base: process.env.BASE_URL,
    routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const userStr = localStorage.getItem("user");
    const user = userStr ? JSON.parse(userStr) : null;

    if (to.matched.some(record => record.meta.requireAdmin)) {
        if (user && user.role === 'admin') next();
        else { alert("无权访问管理员后台"); next('/'); }
    } else if (to.matched.some(record => record.meta.requireAuth)) {
        if (user) next();
        else next('/login');
    } else {
        next();
    }
});

export default router