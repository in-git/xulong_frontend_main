import axios from "axios";
import { ref } from "vue";
import { updateLang } from "./api/service/user";
import { getLanguage, setLanguage } from "./store/modules/system/system.utils";
import { getToken } from "./store/modules/user/utils";

export const langList = ref([] as Array<any>);
const host = import.meta.env.VITE_BASEURL;
/* 获取语言列表 */
export async function getLangList() {
  const mapUrl = `${host}/profile/language/language.json`;
  const langConfig = await axios.get<any>(mapUrl);
  const { version: newVersion, data } = langConfig.data;
  const lang = getLanguage().value;
  const { version } = lang;

  /* 当本地与服务器不匹配时更新版本 */

  if (newVersion !== version) {
    lang.version = newVersion;
    if (!version) return data;
    setLanguage(lang.local, null);
  }
  return data;
}

export async function setLang(lang: string) {
  const token = getToken();
  if (!token) return;
  const url = `${host}/profile/language/${lang}.json`;
  const getLang = await axios.get(url);
  const { data } = getLang;
  const oldLang = getLanguage().value;
  if (oldLang.local === lang && !!oldLang.message) return;
  setLanguage(lang, data);
  await updateLang(lang);

  window.location.reload();
}
