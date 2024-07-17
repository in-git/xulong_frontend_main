import { ref } from "vue";

export const showForm = ref(false);

const formObj: Publicize = {
  name: "",
  publicizeSize: "800*450",
  materials: [],
  type: "0",
  objects: [],
  publishTime: [],
  timeZone: ""
};
export const form = ref<Publicize>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
