import { App } from "vue";
import switchIcon from "./icons/switch-icon.vue";
import collapse from "./collapse/index.vue";
import listItem from "./list-item/index.vue";
import checkbox from "./checkbox/index.vue";
import button from "./button/index.vue";
import colorInput from "./input/color-input.vue";
import dragHeader from "./drag/header.vue";
import dragBox from "./drag/index.vue";
import tab from "./tabbar/tab.vue";
import dateInput from "./input/date-input.vue";
import input from "./input/index.vue";
import textImage from "./text/text-image.vue";
import panelFullscreen from "./panel/fullscreen.vue";
export let components = [
  collapse,
  listItem,
  checkbox,
  switchIcon,
  button,
  colorInput,
  dragBox,
  tab,
  dateInput,
  textImage,
  input,
  panelFullscreen,
  dragHeader,
];

/**
 * todo: 导出所有组件
 *
 * */
export default {
  install: (app: App) => {
    components.forEach((component) => {
      app.component(component.name, component);
    });
  },
};
