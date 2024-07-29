import { E_MAJOR } from "@/api/service/template/types";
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
  background: "",
  scale: 1,
  image: []
};

export const themForm = ref<LcdTheme>({
  ...formObj
});

export const resetForm = () => {
  themForm.value = {
    ...formObj
  };
};
export const showBoard = ref(false);
