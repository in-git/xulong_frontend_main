import { Library } from "@/api/service/library/types";
import { FileItem } from "@arco-design/web-vue";
import { ref } from "vue";

const libraryObj: Library = {
  resId: "",
  name: "",
  type: "0",
  lang: "zh",
  word: "",
  uri: "",
  md5: "",
  format: "",
  bytes: 0,
  oss: "",
  status: "",
  deptId: "",
  sizeId: "",
  createBy: "",
  createTime: ""
};
export const library = ref<Library[]>([]);
export const libraryForm = ref<Library>({
  ...libraryObj
});

export const fileList = ref<FileItem[]>([]);
export const showLibraryForm = ref(true);
export const resetLibraryForm = () => {
  fileList.value = [];
  libraryForm.value = {
    ...libraryObj
  };
};

export const selectedImages = ref<Library[]>([]);
