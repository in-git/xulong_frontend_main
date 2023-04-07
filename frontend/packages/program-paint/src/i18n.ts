import { createI18n, useI18n } from "vue-i18n";
import axois from "axios";
import { setLanguage } from "./store/modules/system/system.utils";
const host = import.meta.env.VITE_BASEURL;
/* 获取语言列表 */
export async function getLangList() {
  const mapUrl = `${host}/profile/language/language.json`;
  const { data } = await axois.get(mapUrl);
  return data;
}

export function setLang(lang: string) {
  const url = `${host}/profile/language/${lang}.json`;
  axois.get(url).then((ares) => {
    const { data } = ares;
    setLanguage(lang, data);
  });
}
