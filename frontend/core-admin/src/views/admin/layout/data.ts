import router from "@/router";
import { ref } from "vue";

interface Tabs {
  key: string;
  title: string;
}
export const routerList = ref<Tabs[]>([]);
export const currentRouter = ref<Tabs>();
export const changeRouter = (key: any) => {
  router.push({
    path: `${key}`
  });
};
