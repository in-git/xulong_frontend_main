import router from "@/router";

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
