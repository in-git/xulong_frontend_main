import type { App } from 'vue';
import { admin } from './admin';

export default {
  install(app: App) {
    admin(app);
  },
};
