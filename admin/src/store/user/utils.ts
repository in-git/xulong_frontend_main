import { LocalstorageEnum } from '@/enum/system';

export const getToken = (): string | null => {
  return localStorage.getItem(LocalstorageEnum.TOKEN);
};

export const setToken = (token: string) => {
  localStorage.setItem(LocalstorageEnum.TOKEN, token);
};
