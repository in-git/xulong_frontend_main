import { createRouter, createWebHashHistory } from 'vue-router';
/* 页面中没有挂载路由 */
export default createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: '/',
      meta: { title: '' },
      component: () => import('@/views/admin/layout/login/login.vue'),
      children: [],
    },
  ],
});
