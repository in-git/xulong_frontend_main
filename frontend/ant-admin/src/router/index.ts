import { createRouter, createWebHashHistory } from 'vue-router';

export default createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: 'login',
      meta: { title: 'Login' },
      component: () => import('../views/login/Login.vue'),
    },
  ],
});
