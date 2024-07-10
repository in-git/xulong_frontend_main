import { ref } from "vue";

export const showForm = ref(false);
const formObj: DictData = {
  dictId: "",
  dictValue: "",
  dictName: "",
  dictType: "",
  dictSort: 0,
  status: ""
};
export const form = ref<DictData>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
export const currentDictType = ref("");
