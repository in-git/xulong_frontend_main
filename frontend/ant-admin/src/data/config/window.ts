import type { SystemModule } from '@/store/page/types';
import { nanoid } from 'nanoid';

interface Window {
  title: string;
  w?: number;
  h?: number;
  z?: number;
  component: any;
  id?: string;
  show?: boolean;
  /* Extra data */
  data?: any;
}

/*    */
export const win = ref<Window[]>([]);

export const openWin = (config: Window) => {
  const isExist = win.value.find(e => {
    return e.component === config.component;
  });
  config.show = true;
  config.z = win.value.length;
  if (!config.id) {
    config.id = nanoid();
  }

  if (!isExist) {
    win.value.push(config);
  } else {
    isExist.show = !isExist.show;
  }
};

const whiteList = ['system_setting'];

export const clearWin = () => {
  win.value = win.value.filter(e => {
    return whiteList.includes(e.id || '');
  });
};

export const closeWin = (id: SystemModule) => {
  win.value = win.value.filter(e => {
    if (e.id !== id && e.id !== 'system_setting') {
      return e;
    }
  });
};
