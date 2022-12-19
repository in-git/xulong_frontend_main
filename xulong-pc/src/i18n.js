import Vue from "vue";
import VueI18n from "vue-i18n";

Vue.use(VueI18n);

export const i18n = new VueI18n({
  locale: process.env.VUE_APP_I18N_LOCALE || "zh",
  // fallbackLocale: process.env.VUE_APP_I18N_FALLBACK_LOCALE || "zh",
  messages: {},
});
export const setSourceLanguage = function (lang, message) {
  i18n.setLocaleMessage(lang, { ...message });
};
