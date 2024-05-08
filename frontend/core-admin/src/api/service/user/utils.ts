/* eslint-disable import/prefer-default-export */
import { setLang } from "@/i18n";
import { userStore } from "@/store/modules/user/user";
import { getUserProfile } from "../user";

export const setProfile = async () => {
  const store = userStore();
  const userInfo = await getUserProfile();
  store.$state.userInfo = userInfo.data.user;
  store.$state.paths = userInfo.data.paths;
  const { lang } = userInfo.data.user;
  setLang(lang);
};
