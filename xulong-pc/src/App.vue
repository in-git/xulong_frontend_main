<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
import { setSourceLanguage } from "./i18n";
import { getItem, setItem } from "./utils/storage";
import { get } from "axios";


export default {
  name: "App",
  beforeCreate() {
    /* 当没有设置语言时，设置语言 */
    // this.$i18n.locale = this.lang;
    var lang = getItem("lang");
    let url = `http://wven.oss-cn-hangzhou.aliyuncs.com/xulong/`;
    if (!lang) {
      setItem("lang", "zh");
      lang="zh"
      this.$i18n.locale = "zh";
    } else {
      this.$i18n.locale = lang;
    }
    get(url + `${lang}.json`).then((res) => {
      console.log("执行了");
      setSourceLanguage.call(this, lang, res.data);
    });
  },
};
</script>
