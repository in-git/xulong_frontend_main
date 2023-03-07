import { createRouter, createWebHashHistory, RouteRecordRaw } from "vue-router";

const routes: Array<RouteRecordRaw> = [
  {
    path: "/",
    name: "login",
    component: () => import(/* webpackChunkName: "LOGIN-VUE" */ "@/layout/LoginVue.vue")
  },
  {
    path: "/home",
    name: "home",
    component: () => import(/* webpackChunkName: "Home" */ "@/layout/HomeVue.vue"),
    children: [
      {
        path: "/home",
        redirect: "/home/homePage"
      },
      {
        path: "homePage",
        name: "homePage",
        component: () => import(/* webpackChunkName: "HomePage" */ "@/views/modules/home/index.vue")
      }
    ]
  },
  { path: "/", redirect: { name: "login" } }
];

const router = createRouter({
  // history 模式,hash模式:createWebHashHistory()
  history: createWebHashHistory(),
  routes
});

export default router;
