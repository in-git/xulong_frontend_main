import { LOCALSTORAGE_ENUM } from '@/enum/system';

export const getToken = (): string | null => {
  return localStorage.getItem(LOCALSTORAGE_ENUM.TOKEN);
};

export const setToken = (token: string) => {
  localStorage.setItem(LOCALSTORAGE_ENUM.TOKEN, token);
};
