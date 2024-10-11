import axios from "axios";
import { ref } from "vue";
import { updateLang } from "./api/service/user";
import { getLanguage, setLanguage } from "./store/modules/system/system.utils";

export const langList = ref([] as Array<any>);
const host = import.meta.env.VITE_BASEURL;

/* 获取语言列表 */
export const getLangList = async () => {
  const mapUrl = `${host}/profile/language/language.json`;
  const langConfig = await axios.get<any>(mapUrl);
  const { data } = langConfig.data;
  langList.value = data;
  return data;
};

export const setLang = async (lang: string) => {
  const url = `${host}/profile/language/${lang}.json`;
  const getLang = await axios.get(url);
  const { data } = getLang;
  const oldLang = getLanguage().value;
  if (oldLang.local === lang && !!oldLang.message) return;
  setLanguage(lang, data);

  window.location.reload();
};

export const updateUserLang = async (lang: string) => {
  await updateLang(lang);
  await setLang(lang);
};
