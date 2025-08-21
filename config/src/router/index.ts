import { createRouter, createWebHashHistory } from 'vue-router';
/* 页面中没有挂载路由 */
export default createRouter({
  history: createWebHashHistory(),
  routes: [
    // {
    //   path: '/acquisitionTool',
    //   name: 'acquisitionTool',
    //   component: () => import('@/views/AcquisitionTool/Main.vue'),
    //   children: [],
    // },
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/Home/index.vue'),
    },
    {
      path: '/station',
      name: 'station',
      component: () => import('@/views/Station/index.vue'),
    },
    {
      path: '/connection',
      name: 'connection',
      component: () => import('@/views/Connection/index.vue'),
    },
  ],
});
