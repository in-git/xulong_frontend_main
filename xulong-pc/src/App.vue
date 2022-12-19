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
    console.log(process.env);
    /* 当没有设置语言时，设置语言 */
    var lang = getItem("lang");
    var host = process.env.VUE_APP_BASE_HOST;
    console.log(host);
    var mapUrl = `${host}/epts-api/profile/language/language.json`;
    // "http://localhost:9020/epts-api/profile/language/language.json";
    var { data } = await get(mapUrl);
    setLangMap.call(this, data);
    if (!lang) {
      setItem("lang", "zh");
      lang = "zh";
      this.$i18n.locale = "zh";
    } else {
      this.$i18n.locale = lang;
    }
    get(lang).then((res) => {
      setSourceLanguage.call(this, lang, res.data);
    });
  },
};
</script>
