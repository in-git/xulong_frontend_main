import { Library } from "@/api/service/library/types";
import { IQueryParams } from "@/interface/http/IAxios";
import { FileItem } from "@arco-design/web-vue";
import { ref } from "vue";

// 类型（0图片 1视频 2字体 3文档 4归档 5其他
const libraryObj: Library = {
  resId: undefined,
  name: "",
  type: "0",
  lang: "zh",
  word: "",
  uri: "",
  md5: "",
  format: "",
  bytes: 0,
  oss: "0",
  status: "",
  deptId: "",
  sizeId: "",
  createBy: "",
  createTime: ""
};

export const libraryQuery = ref<IQueryParams>({
  pageNum: 0,
  pageSize: 0,
  total: 0
});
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
export const storeOptions = [
  {
    label: "Cloud",
    value: "0"
  },
  {
    label: "Local",
    value: "1"
  }
];
