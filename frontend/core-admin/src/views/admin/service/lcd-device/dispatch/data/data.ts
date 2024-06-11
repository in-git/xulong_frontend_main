import { ref } from "vue";
import { DragBox } from "../../../theme/board/data/types";

export const currentTemplate = ref<string>();
export const previewImage = ref<string>("");
export const productId = ref<string[]>();
//
export const currentComponent = ref<DragBox>();
export const canvasConfig = ref({
  width: 0,
  height: 0,
  background: "",
  id: ""
});

export const componentList = ref<DragBox[]>([]);
