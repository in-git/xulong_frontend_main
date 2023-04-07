import { createRouter, createWebHistory, RouteRecordRaw } from "vue-router";
const routes: Array<RouteRecordRaw> = [
  {
    path: "/paint",
    name: "paint",
    component: () => import("../views/paint/layout/ContainerVue.vue"),
  },
  {
    path: "/home",
    name: "home",
    component: () => import("../views/admin/layout/HomeVue.vue"),
  },
  {
    path: "/",
    name: "login",
    component: () => import("../views/admin/login/LoginVue.vue"),
  },
];
const router = createRouter({
  history: createWebHistory(),
  routes,
});
export default router;
