import router from "@/router";
import { ref } from "vue";

interface Tabs {
  key: string;
  title: string;
}
// eslint-disable-next-line import/prefer-default-export
export const routerList = ref<Tabs[]>([]);
export const currentRouter = ref<Tabs>();
export const changeRouter = (key: any) => {
  router.push({
    path: `${key}`
  });
};
