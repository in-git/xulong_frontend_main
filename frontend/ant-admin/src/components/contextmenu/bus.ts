import { ref } from 'vue';
import type { ContextmenuConfig } from './types';

export const contextmenuConfig = ref<ContextmenuConfig>({
  left: 0,
  top: 0,
  show: false,
  data: [],
  target: undefined,
  contextmenu: [],
});
export const showContextMenu = () => {};
