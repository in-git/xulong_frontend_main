import { BrowserWindow, ipcMain } from 'electron';
import fs from 'fs';
const readFileListener = () => {
  ipcMain.on('readFile', (e, data) => {
    fs.writeFile('./test.txt', data, (err) => {
      console.log(err);
    });
  });
  ipcMain.on('event', (e, data) => {});
};
export { readFileListener };
