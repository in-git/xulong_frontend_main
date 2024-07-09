import { ref } from "vue";

export const showForm = ref(false);
const formObj: DictType = {
  id: "",
  dictName: "",
  dictType: "",
  status: ""
};
export const form = ref<DictType>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
