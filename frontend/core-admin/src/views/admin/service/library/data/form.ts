import { Library } from "@/api/service/library/types";
import { ref } from "vue";

const formObj: Library = {
  resId: "",
  name: "",
  type: "0",
  lang: "zh",
  word: "",
  uri: "",
  md5: "",
  format: "",
  bytes: 0,
  deptId: "",
  sizeId: "",
  createBy: "",
  createTime: "",
  share: "1",
  status: "1",
  oss: "0",
  cover: ""
};
export const libraryForm = ref<Library>({
  ...formObj
});
export const showLibraryForm = ref(false);
export const resetLibraryForm = () => {
  libraryForm.value = {
    ...formObj
  };
};
