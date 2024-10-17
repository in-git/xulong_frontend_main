import { Routers } from "@/api/service/system/types";
import { ref } from "vue";

export const menuList = ref<Routers[]>([]);

/**
 *  允许进入首页
 *
 * */
export const goHome = (path?: string) => {
  window.location.href = path || "/";
};
