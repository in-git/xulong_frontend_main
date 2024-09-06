import { createRouter, createWebHashHistory } from 'vue-router';
/* 页面中没有挂载路由 */
export default createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: 'login',
      meta: { title: '' },
      component: () => import('@/views/login/login.vue'),
      children: [],
    },
    {
      path: '/main',
      name: 'main',
      meta: { title: '' },
      component: () => import('@/views/main/Main.vue'),
      children: [],
    },
  ],
});
