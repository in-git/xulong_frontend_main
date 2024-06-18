import { ref } from "vue";
import { DragBox } from "../../../theme/board/data/types";

export const currentTemplate = ref<string>();
export const previewImage = ref<string>("");

export const selectedProductIds = ref<string[]>([]);
/* 用户触发预览 */
export const previewToggle = ref(0);
export const componentObj: DragBox = {
  x: 0,
  y: 0,
  w: 0,
  h: 0,
  templateId: "",
  imageSrc: "",
  id: "",
  draggable: false,
  resizable: false,
  productIds: [],
  name: "",
  z: 0,
  version: 0
};

//
export const currentComponent = ref<DragBox>({
  ...componentObj
});
export const canvasConfig = ref({
  width: 0,
  height: 0,
  background: "",
  id: ""
});

export const componentList = ref<DragBox[]>([]);
