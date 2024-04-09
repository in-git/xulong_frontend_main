import type { SystemSize } from "@/api/service/size/types";
import { ref } from "vue";

export const sizeShowForm = ref(false);
const form: SystemSize = {
  sizeId: "",
  sizeDesc: "",
  width: 0,
  height: 0,
  createTime: null,
  updateTime: null
};
export const sizeForm = ref<SystemSize>({
  ...form
});

export const sizeResetForm = () => {
  sizeForm.value = {
    ...form
  };
};
