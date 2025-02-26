type KV = {
  label: string;
  value: string;
};
export const goodsList = ref<KV[]>([]);
export const selectedGoods = ref<string[]>();
export const showDispatch = ref(false);
/* 根据类型不同加载不同模版 */
export const deviceMode = ref<"lcd" | "ink">("ink");
export const currentScreen = ref("a");
