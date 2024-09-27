import { createI18n } from 'vue-i18n';
import zh from './messages/zh';
import en from './messages/en';
import zhCn from 'ant-design-vue/es/locale/zh_CN';
import en_US from 'ant-design-vue/es/locale/en_US';
import th_TH from 'ant-design-vue/es/locale/th_TH';
import th from './messages/th';

export const langMap: any = {
  zh: zhCn,
  en: en_US,
  th: th_TH,
};
// 创建 i18n 对象
const i18n = createI18n({
  legacy: false,
  globalInjection: true, // 全局模式，可以直接使用 $t
  locale: localStorage.getItem('lang') || 'zh',
  messages: {
    zh,
    en,
    th,
  },
});

export const initialI18 = () => {};
export default i18n;
