import {
  canvasConfig,
  componentList,
  themeData,
  currentComponent,
  selectedProductIds
} from "./data";

// eslint-disable-next-line import/prefer-default-export
export const clearCanvasData = () => {
  canvasConfig.value = { ...themeData };
  componentList.value = [];
  currentComponent.value = undefined;
  selectedProductIds.value = [];
};
