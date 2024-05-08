import { IStore } from "@/api/service/store/types";
import { ref } from "vue";

export const showForm = ref(false);
const formObj: IStore = {
  id: "",
  parentId: "",
  storeName: "",
  storeManager: "",
  telephone: "",
  equipmentCount: null,
  createTime: "",
  username: "",
  password: "",
  userId: "",
  storeNo: ""
};
export const form = ref<IStore>({
  ...formObj
});

export const sizeResetForm = () => {
  form.value = {
    ...formObj
  };
};
