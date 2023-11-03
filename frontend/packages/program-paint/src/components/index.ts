import { App } from 'vue';
import icon from './icons/index.vue';
import switchIcon from './icons/switch-icon.vue';
import collapse from './collapse/index.vue';
import xlistItem from './list-item/index.vue';
import drag from './drag/index.vue';
import xDragHeader from './drag/header.vue';

export const components = [
  icon,
  collapse,
  switchIcon,
  xlistItem,
  drag,
  xDragHeader,
];

/**
 * 注释: 导出所有组件
 *
 * */
export default {
  install: (app: App) => {
    components.forEach((component) => {
      app.component(component.name, component);
    });
  },
};
