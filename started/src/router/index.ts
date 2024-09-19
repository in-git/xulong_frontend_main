import { createRouter, createWebHashHistory } from 'vue-router';
/* 页面中没有挂载路由 */
export default createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      redirect: '/main',
      path: '/',
    },
    {
      path: '/main',
      name: 'main',
      meta: { title: '' },
      component: () => import('@/views/modules/main/Main.vue'),
      children: [],
    },
  ],
});
