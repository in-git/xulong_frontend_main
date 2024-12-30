import { ipcMain } from 'electron';
import { LISTENER } from '../../types/event.enum';

const globalListener = () => {
  /* 路由跳转 */
  ipcMain.on(LISTENER.READ_FILE, (e, data) => {
    console.log();
  });
};
export { globalListener };
