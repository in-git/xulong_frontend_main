import { LibrarySize } from "@/api/service/library/types";
import { ref } from "vue";

export const libraryObj: LibrarySize = {
  sizeId: "",
  sizeDesc: "",
  width: 0,
  height: 0,
  createTime: ""
};
export const librarySizeForm = ref<LibrarySize>({
  ...libraryObj
});
