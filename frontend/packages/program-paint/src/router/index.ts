import { getToken } from "@/store/modules/user/utils";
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
    component: () => import("../views/login/LoginVue.vue"),
  },
];
const router = createRouter({
  history: createWebHistory(),
  routes,
});
router.beforeEach((to, from) => {
  console.log(to, from);
  const token = getToken();
  if (to.path === "/home" && !token) {
    console.log("驳回");
    return { name: "login" };
  }
});
export default router;
