import axios from 'axios';
import { langOptions } from './data/options/lang';
import { pageStore } from './store/page/utils';

interface LangResponse {
  data: LangOptions[];
  version: number;
}

export const loadLanguagePack = async () => {
  const store = pageStore();
  const http = axios.create();
  const { data } = await http.get<LangResponse>(
    `${store.$state.baseUrl}/profile/language/language.json`,
  );
  langOptions.value = data.data;
};

export const setAxiosConfig = () => {
  const page = pageStore();
  /* timeout */
  axios.defaults.timeout = page.$state.timeout;
  axios.defaults.baseURL = page.$state.baseUrl;
};
