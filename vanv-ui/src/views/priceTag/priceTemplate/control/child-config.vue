<template>
  <div class="pt-0 px-1">
    <component :is="component" :key="false" v-if="!!component"></component>
    <div v-else>
      <div class="text-center">
        <div class="text-center text-muted text-small">没有选中图形</div>
        <img
          src="@/assets/images/undraw_fitting_piece_re_pxay.svg"
          class="w-50"
        />
      </div>
    </div>
    <side-attribute></side-attribute>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
const path = require("path");
const svgNameList = ["star", "circle", "heart", "triangle"];
const files = require.context("./shape/", false, /\.vue$/);
const modules = {};
files.keys().forEach((key) => {
  const name = path.basename(key, ".vue");
  modules[name] = files(key).default || files(key);
});
import SideAttribute from "./side-attribute.vue";
export default {
  components: {
    modules,
    SideAttribute,
  },
  data() {
    return {
      component: null,
      showConfig: false,
    };
  },
  computed: {
    ...mapGetters(["activeObject"]),
  },
  watch: {
    activeObject: {
      handler(val) {
        for (const key in modules) {
          if (modules[key].name === "x-" + val.class) {
            this.component = modules[key];
          } else if (svgNameList.includes(val.class)) {
            this.component = modules["x-svg"];
          }
        }
      },
      deep: true,
    },
  },
};
</script>
