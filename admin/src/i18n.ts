import { createI18n } from 'vue-i18n';
import axios from 'axios';
import { LocalstorageEnum } from './enum/system';
const host = import.meta.env.VITE_BASEURL;

interface LangList {
  data: Datum[];
  version: number;
}

interface Datum {
  resource: string;
  value: string;
  key: string;
}
const http = axios.create();
const getLangList = async () => {
  const mapUrl = `${host}/profile/language/language.json`;
  const { data } = await http.get<LangList>(mapUrl);
  return data;
};
const i18n = createI18n({
  locale: 'en',
  fallbackLocale: 'en',
});

export const initI18n = async () => {
  await getLangList();
  await setMessage();
};

/* 设置语言 */
export const setMessage = async () => {
  const locale = localStorage.getItem(LocalstorageEnum.LANG) || 'en';
  const url = `${host}/profile/language/${locale}.json`;
  const { data } = await http.get(url);
  i18n.global.setLocaleMessage(locale, data);
};
