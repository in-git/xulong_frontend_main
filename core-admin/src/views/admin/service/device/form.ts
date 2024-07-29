import { ref } from "vue";

type KV = {
  label: string;
  value: string;
};
export const goodsList = ref<KV[]>([]);
export const selectedGoods = ref<string[]>();
export const showDispatch = ref(false);
