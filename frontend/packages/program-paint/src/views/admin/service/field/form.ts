import { ref } from "vue";
import { Field } from "@/api/service/field/type";

export const form = ref<Field>({
  modal: false,
  fieldId: "",
  fieldCode: "",
  fieldName: "",
  status: "0",
  isDel: "N",
  filedType: 0,
});
export const resetForm = ()=>{
  form.value={
    modal: false,
    fieldId: "",
    fieldCode: "",
    fieldName: "",
    status: "0",
    isDel: "N",
    filedType: 0,
  }
}