import translate from "@/hook/useTranslate";
import { ref } from "vue";
const t = translate("尺寸管理");
const formData = {
  show: false,
  resolutionId: "",
  width: undefined,
  height: undefined,
  description: undefined,
  dpi: 300,
  mode: "0",
  scale: 1,
  toRotate: 1,
  code: "",
};
export const formModal = ref(formData);
export const resetForm = () => {
  formModal.value = { ...formData };
};

export const rotateOptions = [
  {
    label: t.value["是"],
    value: 0,
  },
  {
    label: t.value["否"],
    value: 1,
  },
];
