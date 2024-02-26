import { nanoid } from 'nanoid';

interface Window {
  title: string;
  w?: number;
  h?: number;
  z?: number;
  component: any;
  id?: string;
  show?: boolean;
}

/*    */
export const win = ref<Window[]>([]);

export const openWin = (config: Window) => {
  const isExist = win.value.find(e => {
    return e.component === config.component;
  });
  config.show = true;
  config.z = win.value.length;
  config.id = nanoid();
  if (!isExist) {
    win.value.push(config);
  } else {
    isExist.show = !isExist.show;
  }
};
