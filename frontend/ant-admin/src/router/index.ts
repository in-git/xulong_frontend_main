import { createRouter, createWebHashHistory } from 'vue-router';
export const routes = [
  {
    path: '/',
    redirect: '/login',
  },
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
    children: [],
  },
];
export default createRouter({
  history: createWebHashHistory(),
  routes,
});
