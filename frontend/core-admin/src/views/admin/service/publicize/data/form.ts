import { ref } from "vue";

export const showForm = ref(false);
const formObj: Publicize = {
  name: "",
  publicizeSize: "1280*800",
  materials: [],
  type: "0",
  objects: [],
  publishTime: []
};
export const form = ref<Publicize>({
  ...formObj
});

export const sizeResetForm = () => {
  form.value = {
    ...formObj
  };
};
