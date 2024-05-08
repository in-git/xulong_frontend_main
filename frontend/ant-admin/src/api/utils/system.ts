import { win } from '@/data/config/window';
import router from '@/router';
import { useAuthStore } from '@/store/auth/auth';
import { setToken } from '@/store/user/utils';
import axios from 'axios';
import type { Feedback } from '../config/types';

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
  const authStore = useAuthStore();
  setToken('');
  win.value = [];
  authStore.menus = [];
  authStore.currentMenu = [];
  router.push({
    name: 'login',
  });
  return axios.get<Feedback>('/logout');
};
