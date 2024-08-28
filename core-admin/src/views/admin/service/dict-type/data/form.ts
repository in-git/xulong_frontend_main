import { ref } from "vue";

export const showForm = ref(false);
const formObj: DictType = {
  dictId: "",
  dictName: "",
  dictType: "",
  dictValue: ""
};
export const form = ref<DictType>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
