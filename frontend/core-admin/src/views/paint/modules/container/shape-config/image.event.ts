import { Library } from "@/api/service/library/types";
import { currentShape } from "@/data/bus/shapes";
import { ref } from "vue";

export const showFileSelector = ref(false);
export const setImage = (urlList: Library[]) => {
  const url = urlList[0].uri;
  currentShape.value.src = url;
  currentShape.value.cacheSrc = url;
};
