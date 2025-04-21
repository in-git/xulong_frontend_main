import { GoodsCategory } from "@/api/service/classify/types";

export const showForm = ref(false);
const formObj: GoodsCategory = {
  categoryId: "",
  categoryName: ""
};
export const form = ref<GoodsCategory>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
