import { LibrarySize } from "@/api/service/library/types";
import { ref } from "vue";

export const sizeShowForm = ref(false);
const form: LibrarySize = {
  sizeId: "",
  sizeDesc: "",
  width: 0,
  height: 0,
  createTime: ""
};
export const sizeForm = ref<LibrarySize>({
  ...form
});

export const sizeResetForm = () => {
  sizeForm.value = {
    ...form
  };
};
