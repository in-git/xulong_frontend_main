import { ref } from "vue";
import { LcdGroup, LcdTheme } from "@/api/service/theme/types";
import { useCloned } from "@vueuse/core";
import { DragBox } from "../../../theme/board/data/types";

export const currentTemplate = ref<string>("");
export const previewImage = ref<string>("");
export const groupIndex = ref(0);
export const currentGroup = ref<LcdGroup>({
  groupId: "",
  name: "",
  count: 0,
  items: []
});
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
  version: 0,
  scale: 1,
  placeholders: "0"
};
export const themeData: LcdTheme = {
  width: 800,
  height: 1200,
  background: "",
  scale: 1,
  themeId: "",
  themeName: "",
  deptId: "",
  image: [],
  imgSrc: "",
  category: "",
  share: "0",
  groupsId: "",
  groupsIndex: 0,
  texture: "",
  videoArea: 0,
  func: "",
  priority: 0,
  createTime: "",
  updateTime: null,
  placeholders: "0"
};
export const currentComponent = ref<DragBox>();
export const canvasConfig = ref<LcdTheme>(useCloned(themeData).cloned.value);

export const componentList = ref<DragBox[]>([]);
export const themeList = ref<LcdTheme[]>([]);
