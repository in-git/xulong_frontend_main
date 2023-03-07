import { createRouter, createWebHashHistory, RouteRecordRaw } from "vue-router";

const routes: Array<RouteRecordRaw> = [
  {
    path: "/",
    name: "login",
    component: () => import(/* webpackChunkName: "LOGIN-VUE" */ "@/views/layout/LoginVue.vue")
  },
  {
    path: "/home",
    name: "home",
    component: () => import(/* webpackChunkName: "Home" */ "@/views/layout/HomeVue.vue")
  },
  { path: "/", redirect: { name: "login" } }
];

const router = createRouter({
  // history 模式,hash模式:createWebHashHistory()
  history: createWebHashHistory(),
  routes
});

export default router;
