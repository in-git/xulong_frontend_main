import { getRouters } from "@/api/service/system/menu";
import { Routers } from "@/api/service/system/types";
import router from "@/router";
import { ref } from "vue";
/**
 * 注释: 去首页
 *
 * */
export const routerPush = (path?: string) => {
  router.push({
    path: path || "/home"
  });
};
export const menuList = ref<Routers[]>([]);
export const getMenus = async () => {
  const res = await getRouters();
  if (res.code === 200) {
    menuList.value = res.data.filter((item: any) => item.path);
    const path = `/${menuList.value[0].children[0].path}/`;
    router.push({
      path: path || "/home"
    });
  }
};
