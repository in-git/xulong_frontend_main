import { Library } from "@/api/service/library/types";

export const libraryForm = ref<Library>({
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
  share: "0",
  status: "0",
  oss: "0",
  cover: "",
  mode: "0"
});
export const showLibraryForm = ref(false);
