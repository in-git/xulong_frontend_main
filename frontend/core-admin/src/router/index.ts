import { getToken } from "@/store/modules/user/utils";
import { createRouter, createWebHashHistory, RouteRecordRaw } from "vue-router";

export const routes: Array<RouteRecordRaw> = [
  {
    path: "/paint",
    name: "paint",
    component: () => import("../views/paint/layout/ContainerVue.vue")
  },
  {
    path: "/home",
    name: "home",
    component: () => import("../views/admin/layout/HomeVue.vue"),
    children: [
      {
        path: "/home",
        name: "home",
        component: () => import("@/views/admin/service/home/home.vue")
      },
      {
        path: "/station",
        name: "station",
        component: () => import("@/views/admin/service/station/station.vue")
      },
      {
        path: "/priceTag",
        name: "priceTag",
        component: () => import("@/views/admin/service/priceTag/priceTag.vue")
      },
      {
        path: "/goods",
        name: "goods",
        component: () => import("@/views/admin/service/goods/goods.vue")
      },
      {
        path: "/field",
        name: "field",
        component: () => import("@/views/admin/service/field/field.vue")
      },
      {
        path: "/template",
        name: "template",
        component: () => import("@/views/admin/service/template/template.vue")
      },
      {
        path: "/user",
        name: "user",
        component: () => import("@/views/admin/service/user/user.vue")
      },
      {
        path: "/scheduled",
        name: "scheduled",
        component: () => import("@/views/admin/service/scheduled/scheduled.vue")
      },
      {
        path: "/store",
        name: "store",
        component: () => import("@/views/admin/service/store/store.vue")
      },
      {
        path: "/market",
        name: "market",
        component: () => import("@/views/admin/service/market/market.vue")
      },
      {
        path: "/role",
        name: "role",
        component: () => import("@/views/admin/service/role/role.vue")
      },
      {
        path: "/menu",
        name: "menu",
        component: () => import("@/views/admin/service/menu/menu.vue")
      },
      {
        path: "/resolution",
        name: "resolution",
        component: () => import("@/views/admin/service/resolution/resolution.vue")
      },
      {
        path: "/light-queue",
        name: "light-queue",
        component: () => import("@/views/admin/service/light-queue/light-queue.vue")
      },
      {
        path: "/sendqueue",
        name: "sendqueue",
        component: () => import("@/views/admin/service/sendqueue/sendqueue.vue")
      },
      {
        path: "/lcd-queue",
        name: "lcd-queue",
        component: () => import("@/views/admin/service/lcd-queue/lcd-queue.vue")
      },
      {
        path: "/lcd-device",
        name: "lcd-device",
        component: () => import("@/views/admin/service/lcd-device/lcd-device.vue")
      },
      {
        path: "/resource",
        name: "resource",
        component: () => import("@/views/admin/service/resource/resource.vue")
      },
      {
        path: "/review",
        name: "review",
        component: () => import("@/views/admin/service/review/review.vue")
      },
      {
        path: "/library",
        name: "library",
        component: () => import("@/views/admin/service/library/library.vue")
      },
      {
        path: "/library-size",
        name: "library-size",
        component: () => import("@/views/admin/service/library-size/library-size.vue")
      },
      {
        path: "/upgrade",
        name: "upgrade",
        component: () => import("@/views/admin/service/upgrade/upgrade.vue")
      },
      {
        path: "/price-change-record",
        name: "price-change-record",
        component: () => import("@/views/admin/service/price-change-record/index.vue")
      }
    ]
  },
  {
    path: "/",
    name: "login",
    component: () => import("../views/login/LoginVue.vue")
  }
];
const router = createRouter({
  history: createWebHashHistory(),
  routes
});
router.beforeEach((to) => {
  const token = getToken();
  if (to.path === "/home" && !token) {
    return { name: "login" };
  }
  return undefined;
});
export default router;
