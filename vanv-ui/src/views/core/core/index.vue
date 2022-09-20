<template>
  <div class="core flex px-2" v-hotkey="keyMap">
    <pannel></pannel>
    <Main></Main>
    <config></config>
    <contextmenu :list="contextmenu.list" :width="240"></contextmenu>
    <preview v-show="preview.show"></preview>
  </div>
</template>

<script>
import "font-awesome/css/font-awesome.min.css";
import "@/assets/styles/anime.css";
import "./theme.css";
import pannel from "../service-components/panel.vue";
import Main from "../service-components/main.vue";
import Config from "../service-components/config.vue";
import { setShapeConfig } from "../mixin/store";
import { mapGetters } from "vuex";
import Contextmenu from "../components/contextmenu.vue";
import keyMapMixin from "../data/keymap";
import Preview from "../service-components/preview.vue";
import { getById } from "../mixin/store.utils";

export default {
  components: { pannel, Main, Config, Contextmenu, Preview },
  mixins: [keyMapMixin],
  mounted() {
    this.$store.commit("app/CLOSE_SIDEBAR");
    window.addEventListener("keyup", this.reset);
    window.addEventListener("blur", this.reset);
    window.addEventListener("mouseup", this.mouseup);
  },
  methods: {
    mouseup(event) {
      this.$store.commit("templateAddon/setMouseup", event);
    },
    reset() {
      var item = getById.call(this, this.id);
      if (item.class === "qrcode") {
        return;
      }
      if (!this.id) return;
      setShapeConfig.call(this, {
        lockAspectRatio: false,
        axis: "both",
      });
    },
  },
  /* 销毁组件移除事件 */
  destroyed() {
    window.removeEventListener("keyup", this.reset);
    window.removeEventListener("blur", this.reset);
    window.removeEventListener("mouseup", this.mouseup);
  },
  computed: {
    ...mapGetters([
      "stage",
      "contextmenu",
      "active",
      "templateList",
      "preview",
      "selectedGroup",
      "id",
    ]),
  },
};
</script>

<style lang="scss" scoped>
.core {
  font-size: 12px;
  color: #333;
  height: 100vh;
  overflow: hidden;
  background-color: #f8f8f8;
  user-select: none;
  position: fixed;
  top: 0;
  width: calc(100vw - 50px);
  left: 50px;
  z-index: 1000;
}
#canvas {
  left: 50%;
  top: 0;
  z-index: 1000000 !important;
  border: 1px solid #000;
  position: fixed;
}
</style>
