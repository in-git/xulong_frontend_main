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
  image: [],
  imgSrc: "",
  category: "",
  share: "1",
  major: "0"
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
