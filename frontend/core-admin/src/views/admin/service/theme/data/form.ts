import { LcdTheme } from "@/api/service/theme/types";
import { ref } from "vue";

export const showForm = ref(false);

const formObj: LcdTheme = {
  themeId: "",
  themeName: "",
  themeBoard: "",
  deptId: null,
  width: undefined,
  height: undefined,
  background: ""
};

export const themForm = ref<LcdTheme>({
  ...formObj
});

export const sizeResetForm = () => {
  themForm.value = {
    ...formObj
  };
};
export const showBoard = ref(false);
