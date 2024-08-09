import { ref } from "vue";
import { createRouter, createWebHashHistory, RouteRecordRaw } from "vue-router";

const modules: any = import.meta.glob("../views/admin/service/*/*.vue");
const extractFileName = (filePath: string): string => {
  // 使用 '/' 进行路径分割，并取最后一个元素作为文件名
  const parts = filePath.split("/");
  const fileNameWithExtension = parts[parts.length - 1];

  // 去除文件扩展名部分
  const fileNameWithoutExtension = fileNameWithExtension.split(".")[0];

  return fileNameWithoutExtension;
};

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
