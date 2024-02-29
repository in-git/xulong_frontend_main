import { win } from '@/data/config/window';
import router from '@/router';
import { setToken } from '@/store/user/utils';
import axios from 'axios';
import type { Feedback } from './types';

export const downloadSystemFile = async (blob: Blob, fileName: string) => {
  const blobUrl = URL.createObjectURL(blob);

  const downloadLink = document.createElement('a');
  downloadLink.href = blobUrl;
  downloadLink.download = fileName;

  // 模拟点击下载链接
  document.body.appendChild(downloadLink);
  downloadLink.click();

  // 清理
  document.body.removeChild(downloadLink);
  URL.revokeObjectURL(blobUrl);
};
export const logout = () => {
  setToken('');
  win.value = [];

  router.push({
    name: 'login',
  });
  return axios.get<Feedback>('/logout');
};
