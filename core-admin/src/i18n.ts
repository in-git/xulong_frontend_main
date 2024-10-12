import axios from "axios";
import { ref } from "vue";
import { updateLang } from "./api/service/user";
import { getLanguage, setLanguage } from "./store/modules/system/system.utils";
import { systemStore } from "./store/modules/system/system";

export const langList = ref([] as Array<any>);
const host = import.meta.env.VITE_BASEURL;

export const setLang = async (lang: string) => {
  const url = `${host}/profile/language/${lang}.json`;
  const getLang = await axios.get(url);
  const { data } = getLang;
  const oldLang = getLanguage().value;
  if (oldLang.local === lang && !!oldLang.message) return;
  setLanguage(lang, data);
};

export const updateUserLang = async (lang: string) => {
  await updateLang(lang);
  await setLang(lang);
  window.location.reload();
};
/* 获取语言列表 */
export const getLangList = async () => {
  const systemData = localStorage.getItem("system");
  const mapUrl = `${host}/profile/language/language.json`;
  const langConfig = await axios.get<any>(mapUrl);
  let localVersion = "";
  if (systemData) {
    const systemJson = JSON.parse(systemData);
    localVersion = systemJson.language.version;
  }

  const { data, version } = langConfig.data;
  if (localVersion === version) {
    setLang("zh");
    return null;
  }
  langList.value = data;
  return data;
};
