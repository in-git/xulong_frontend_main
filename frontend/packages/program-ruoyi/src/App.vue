<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
import { setSourceLanguage } from "./i18n";
import { getItem, setItem } from "./utils/storage";
import { get } from "axios";
import { setLangMap } from "./store/utils/app";
export default {
  name: "App",
  async beforeCreate() {
    var lang = getItem("lang");
    var host = process.env.VUE_APP_BASE_HOST;
    var prefix = process.env.VUE_APP_BASE_API; /* 路径前缀 */
    var mapUrl = `${host}${prefix}/profile/language/language.json`;
    var { data } = await get(mapUrl);
    setLangMap.call(this, data);
    console.log(lang);
    /* 当没有设置语言时，设置语言 */
    if (!lang) {
      let zh = `${host}${prefix}/profile/language/zh.json`;
      console.log("====");
      get(zh)
        .then((res) => {
          console.log("run-----------");
          var langData = res.data;
          setItem("langPackage", JSON.stringify(langData));
          setSourceLanguage.call(this, lang, langData);
        })
        .catch((err) => {
          console.log("err", err);
        });
      setItem("lang", zh);
      window.location.reload();
    } else {
      this.$i18n.locale = lang;
      var langPackage = getItem("langPackage");
      /*  */
      if (!langPackage) {
        get(lang).then((res) => {
          setSourceLanguage.call(this, lang, res.data);
        });
      } else {
        setSourceLanguage.call(this, lang, langPackage);
      }
    }
  },
};
</script>
