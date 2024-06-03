import { ref } from "vue";

export const showForm = ref(false);
const formObj: any = {};
export const form = ref<any>({
  ...formObj
});

export const sizeResetForm = () => {
  form.value = {
    ...formObj
  };
};
export const showBoard = ref(false);
