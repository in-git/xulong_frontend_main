import { getRouters } from "@/api/service/system/menu";
import { Routers } from "@/api/service/system/types";
import { ref } from "vue";

export const menuList = ref<Routers[]>([]);

export const getMenus = async () => {
  const res = await getRouters();
  if (res.code === 200) {
    menuList.value = res.data.filter((item: any) => item.path);
  }
};

/**
 *  允许进入首页
 *
 * */
export const gotoHome = (path?: string) => {
  window.location.href = path || "/";
};
