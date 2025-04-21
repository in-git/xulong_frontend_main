import {
  canvasConfig,
  componentList,
  themeData,
  currentComponent,
  selectedProductIds
} from "./data";

export const clearCanvasData = () => {
  canvasConfig.value = { ...themeData };
  componentList.value = [];
  currentComponent.value = undefined;
  selectedProductIds.value = [];
};
