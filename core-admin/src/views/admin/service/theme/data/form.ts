import { LcdTheme } from "@/api/service/theme/types";
import { ref } from "vue";

export const showForm = ref(false);

const formObj: LcdTheme = {
  themeId: "",
  themeName: "",
  groupsId: "",
  groupsIndex: 0,
  category: "",
  scale: 0,
  width: 0,
  height: 0,
  background: "",
  texture: "",
  imgSrc: "",
  videoArea: 0,
  share: "",
  func: "",
  priority: 0,
  deptId: "",
  createTime: "",
  updateTime: null,
  placeholders: "0"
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
