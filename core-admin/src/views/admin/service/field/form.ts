import { Field } from "@/api/service/field/type";
import { ref } from "vue";

export const form = ref<Field>({
  modal: false,
  fieldId: "",
  fieldName: "",
  status: "0",
  isDel: "N",
  fieldType: "0"
});
export const resetForm = () => {
  form.value = {
    modal: false,
    fieldId: "",
    fieldName: "",
    status: "0",
    isDel: "N",
    fieldType: "0"
  };
};
