import { ref } from "vue";

type KV = {
  label: string;
  value: string;
};
export const goodsList = ref<KV[]>([]);
export const selectedKeys = ref<string[]>();
export const showDispatch = ref(false);
