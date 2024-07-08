import { getToken } from "@/store/modules/user/utils";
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
    path: "/home",
    name: "home",
    component: () => import("@/views/admin/service/home/home.vue")
  }
];

const router = createRouter({
  history: createWebHashHistory(),
  routes
});
export const loadServiceComponents = () => {
  Object.keys(modules).forEach((path: any) => {
    const name = extractFileName(path);
    router.addRoute({
      path: `/${name}`,
      name,
      component: () => import(/* @vite-ignore */ `${path}`)
    });
  });
};
router.beforeEach((to) => {
  const token = getToken();
  if (to.path === "/home" && !token) {
    return { name: "login" };
  }
  return undefined;
});

export default router;
