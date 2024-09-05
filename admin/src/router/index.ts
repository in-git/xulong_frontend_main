import { createRouter, createWebHashHistory } from 'vue-router';
/* 页面中没有挂载路由 */
export default createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/login',
      name: '/login',
      meta: { title: 'Login' },
      component: () => import('@/views/admin/layout/login/login.vue'),
    },
    {
      path: '/index',
      name: 'index',
      meta: { title: 'Layout' },
      component: () => import('@/views/admin/layout/content/LayoutContent.vue'),
      redirect: {
        name: 'home',
      },
      children: [
        {
          path: 'user-center',
          name: 'use-center',
          meta: { title: 'User' },
          component: () => import('@/views/admin/modules/user-center/user-center.vue'),
        },
      ],
    },
  ],
});
