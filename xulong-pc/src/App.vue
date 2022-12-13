<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { getLang, setLang } from "./store/utils/app";
export default {
  name: "App",
  mounted() {
    /* 当没有设置语言时，设置语言 */

    if (!this.lang) {
      setLang.call(this, "zh");
    }
    this.$i18n.locale = this.lang;
  },
  computed: {
    ...mapGetters(["lang"]),
  },
};
</script>
