import { setProfile } from "@/api/service/user/utils";
import { getToken, setToken } from "@/store/modules/user/utils";
import { ref } from "vue";
import { createRouter, createWebHashHistory, RouteRecordRaw } from "vue-router";

export const routes: Array<RouteRecordRaw> = [
  {
    redirect: "/home",
    path: "/"
  },
  {
    path: "/paint",
    name: "paint",
    component: () => import("../views/paint/layout/ContainerVue.vue")
  },
  {
    path: "/user-settings",
    name: "user-settings",
    component: () => import("../views/admin/service/user-setting/UserSetting.vue")
  },
  {
    path: "/font",
    name: "font",
    component: () => import("../views/admin/service/font/Font.vue")
  },
  {
    path: "/login",
    name: "login",
    component: () => import("../views/login/LoginVue.vue")
  },
  {
    path: "/home",
    name: "home",
    component: () => import("@/views/admin/service/home/home.vue")
  }
];

const router = createRouter({
  history: createWebHashHistory(),
  routes
});
export const globComponents = ref();
const components = import.meta.glob("../views/admin/service/*/*.vue");
/**
 * @description:
 * 加载本地组件
 * 使路径与 数据库中component 的组件路径完全一致
 */
export const loadServiceComponents = () => {
  const obj: any = {};
  Object.keys(components).forEach((path: string) => {
    const component: any = components[path];
    const componentPath = path.replace("../views/admin/service/", "").replace(".vue", "");
    obj[componentPath.split("/")[0]] = component;
  });
  globComponents.value = obj;
  Object.keys(globComponents.value).forEach((e) => {
    router.addRoute({
      name: e,
      component: globComponents.value[e],
      path: `/${e}`
    });
  });
};
export default router;
