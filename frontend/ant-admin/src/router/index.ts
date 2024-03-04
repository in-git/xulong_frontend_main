import { createRouter, createWebHashHistory, type RouteRecordRaw } from 'vue-router';
export const routes: RouteRecordRaw[] = [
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
    path: '/:pathMatch(.*)',
    redirect: '/login',
  },
];

const router = createRouter({
  history: createWebHashHistory(),
  routes,
});

// router.beforeEach(async (to, from, next) => {
//   const token = getToken();
//   if (!token) {
//     next();
//   }
// });
export default router;
