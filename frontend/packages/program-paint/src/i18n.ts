import axois from "axios";
import { setLanguage } from "./store/modules/system/system.utils";
import { updateLang } from "./api/service/user";
const host = import.meta.env.VITE_BASEURL;
/* 获取语言列表 */
export async function getLangList() {
  const mapUrl = `${host}/profile/language/language.json`;
  const { data } = await axois.get(mapUrl);
  return data;
}

export async function setLang(lang: string) {
  const url = `${host}/profile/language/${lang}.json`;
  const getLang = await axois.get(url);
  const { data } = getLang;
  setLanguage(lang, data);
  await updateLang(lang);
  window.location.reload();
}
