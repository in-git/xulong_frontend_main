import { Routers } from "@/api/service/system/types";
import { ref } from "vue";

// eslint-disable-next-line import/prefer-default-export
export const currentNavigation = ref<Routers>({
  children: [],
  component: "",
  hidden: false,
  meta: {
    title: "首页",
    icon: "",
    noCache: false,
    path: "",
    link: ""
  },
  name: "",
  path: "",
  id: ""
});
