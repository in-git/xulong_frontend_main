<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
import { getItem, setItem } from "./utils/storage";
export default {
  name: "App",
  mounted() {
    /* 当没有设置语言时，设置语言 */
    // this.$i18n.locale = this.lang;

    var lang = getItem("lang");
    if (!lang) {
      setItem("lang", "zh");
      this.$i18n.locale = "zh";
    } else {
      this.$i18n.locale = lang;
    }
  },
};
</script>
