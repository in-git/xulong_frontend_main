import { createRouter, createWebHashHistory, type RouteRecordRaw } from 'vue-router';
// 引入进度条插件
import NProgress from 'nprogress';
// 引入对应css样式
import 'nprogress/nprogress.css';

NProgress.configure({
  easing: 'ease', // 动画方式
  showSpinner: false, // 是否显示加载ico
});

export const routes: RouteRecordRaw[] = [
  // {
  //   path: '/',
  //   redirect: '/login',
  // },
  {
    path: '/login',
    name: 'login',
    meta: { title: 'Login' },
    component: () => import('../views/login/Login.vue'),
  },

  {
    path: '/layout',
    name: 'layout',
    component: () => import('../views/layout/Layout.vue'),
    redirect: {
      name: 'welcome',
    },
    children: [
      {
        path: '',
        name: 'welcome',
        component: () => import('@/views/layout/welcome/Welcome.vue'),
      },
      /* This is dynamic routers. All of the vue components will be load.   */
    ],
  },
  {
    path: '/painter',
    name: 'painter',
    component: () => import('@/views/painter/Painter.vue'),
  },
  {
    path: '/springboard',
    name: 'springboard',
    meta: { title: 'springboard' },
    component: () => import('../views/page/springboard/Springboard.vue'),
  },
  {
    path: '/:pathMatch(.*)',
    redirect: '/login',
  },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
});

router.beforeEach(async (to, from, next) => {
  NProgress.start();
  next();
});
router.afterEach(() => {
  NProgress.done();
});
export default router;
