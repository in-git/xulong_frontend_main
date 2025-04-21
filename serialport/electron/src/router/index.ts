import { createRouter, createWebHashHistory, RouteRecordRaw } from 'vue-router';

let routes: RouteRecordRaw[] = [
  {
    component: () => import('@/views/Home.vue'),
    path: '/',
  },
];
export default createRouter({
  history: createWebHashHistory(),
  routes,
});
