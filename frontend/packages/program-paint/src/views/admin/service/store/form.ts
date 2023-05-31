import { ref } from "vue";

export const form = ref({

  modal: false,
  id: "",
  parentId: "",
  storeName: "",
  storeManager: "",
  telephone: "",
  equipmentCount: null,
  createTime: "",
  user: {
    password: "",
    userName: "",
  },
});
