import { ref } from "vue";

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
};
export const formModal = ref(formData);
export const resetForm = () => {
  formModal.value = { ...formData };
};

export const rotateOptions = [
  {
    label: "旋转",
    value: 0,
  },
  {
    label: "不旋转",
    value: 1,
  },
];
