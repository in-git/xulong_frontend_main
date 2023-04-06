import { createI18n } from "vue-i18n";

const i18n = createI18n({
  locale: "zh",
  legacy: false,
  messages: {
    zh: {
      menu: "菜单",
    },
    en: {
      menu: "menu",
    },
  },
  globalInjection: true,
});

export const setLangMessage = (local: string) => {
  console.log(local);
  i18n.global.locale = local as any;
};
export default i18n;
