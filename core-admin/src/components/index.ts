import { type App } from "vue";
import collapse from "./collapse/index.vue";
import xDragHeader from "./drag/header.vue";
import drag from "./drag/index.vue";

export const components = [collapse, drag, xDragHeader];

/**
 * 注释: 导出所有组件
 *
 * */
export default {
  install: (app: App) => {
    components.forEach((component) => {
      // @ts-ignore
      app.component(component.name, component);
    });
  }
};
