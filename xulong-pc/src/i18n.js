import Vue from "vue";
import VueI18n from "vue-i18n";
import sourceData from "./lang/sourceData";
import { downloadText } from "./utils";
import {lang} from "./lang/data"
/* 模块列表，对照excel上modules,动态读取 */
let modules = [];
function getModules(arr) {
  let set = new Set();
  arr.filter((e) => {
    set.add(e.modules)
  });
  return Array.from(set);
}
modules=getModules(sourceData);

/* 语言列表，对照EXCEL上的语言 */
export const langList = [
  {
    text: "俄文",
    value: "ru",
  },
  {
    text: "中文",
    value: "zh",
  },
  {
    text: "英文",
    value: "en",
  },
  {
    text: "西班牙",
    value: "es",
  },
  {
    text: "葡萄牙",
    value: "pt",
  },
];
/* 
  [
      {
        "语言": {
          模块: {
            变量：对应字段,
            变量：对应字段,
            变量：对应字段,
            变量：对应字段,
          },
      },
    }
  ]
*/

/* 获取语言下的模块 */
let _lang = {};
/*  */
langList.forEach((l) => {
  _lang[l.value] = {};
  modules.forEach((m) => {
    /* l.value:语言 */
    _lang[l.value][m] = {};
    /* item:具体数据 */
    sourceData.forEach((item) => {
      let variable = item.英文.split(" ").join("").replace(" ", "");
      for (const key in item) {
        if (key === l.text && m==item.modules) {
          _lang[l.value][m][variable] = item[key];
        }
      }
    });
  });
});
/* 下载 */
downloadText(JSON.stringify(_lang),"翻译文件")
console.log(_lang);

Vue.use(VueI18n);

// function loadLocaleMessages() {
//   const locales = require.context(".//lang", true, /[A-Za-z0-9-_,\s]+\.json$/i);
//   const messages = {};
//   locales.keys().forEach((key) => {
//     const matched = key.match(/([A-Za-z0-9-_]+)\./i);
//     if (matched && matched.length > 1) {
//       const locale = matched[1];
//       messages[locale] = locales(key);
//     }
//   });
//   return messages;
// }

export default new VueI18n({
  locale: process.env.VUE_APP_I18N_LOCALE || "zh",
  fallbackLocale: process.env.VUE_APP_I18N_FALLBACK_LOCALE || "zh",
  messages: lang,
});
