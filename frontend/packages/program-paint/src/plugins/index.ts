import { App, defineAsyncComponent } from 'vue';
import { getFileName } from '../utils/reg';

const components = import.meta.glob('../plugins/*/**.vue');
/**
 * 注释: 导出所有组件
 *
 * */
export default {
  install: (app: App) => {
    // eslint-disable-next-line no-restricted-syntax
    for (const [key, value] of Object.entries(components)) {
      const name = getFileName(key);
      app.component(name, defineAsyncComponent(value as any));
    }
  },
};
