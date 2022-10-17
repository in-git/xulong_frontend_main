<template>
  <div class="core flex px-4" v-hotkey="keyMap">
    <pannel></pannel>
    <Main></Main>
    <config></config>
    <!-- 菜单 -->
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
      if (!!item && item.type === "qrcode") {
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
     this.$store.commit("app/TOGGLE_SIDEBAR");
  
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
  // cursor: url("../../../assets/images/cursor.svg"), move;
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
  user-select: none;
}

</style>
