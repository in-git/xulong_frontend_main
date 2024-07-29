import { E_MAJOR } from "@/api/service/template/types";
import { ThemeComponents } from "@/api/service/theme-coms/types";
import { ref } from "vue";

export const showForm = ref(false);
const formObj: ThemeComponents = {
  scale: 0,
  imgSrc: "",
  deptId: "",
  major: E_MAJOR.MAIN,
  width: 0,
  height: 0,
  templateList: [],
  templateId: "",
  templateName: "",
  templateData: ""
};
export const form = ref<ThemeComponents>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
