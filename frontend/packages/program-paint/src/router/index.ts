import { getToken } from "@/store/modules/user/utils";
import { createRouter, createWebHashHistory, RouteRecordRaw } from "vue-router";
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
    component: () => import("../views/login/LoginVue.vue"),
  },
];
const router = createRouter({
  history: createWebHashHistory(),
  routes,
});
router.beforeEach((to, from) => {
  const token = getToken();
  if (to.path === "/home" && !token) {
    return { name: "login" };
  }
});
export default router;
