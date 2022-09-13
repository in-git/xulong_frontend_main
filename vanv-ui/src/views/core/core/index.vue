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
import { setShapeConfig,  } from "../mixin/store";
import { mapGetters } from "vuex";
import Contextmenu from "../components/contextmenu.vue";
import keyMapMixin from "../data/keymap";
import Preview from "../service-components/preview.vue";

export default {
  components: { pannel, Main, Config, Contextmenu, Preview },
  mixins: [keyMapMixin],
  mounted() {
    this.$store.commit("app/CLOSE_SIDEBAR");
    // window.addEventListener("wheel", this.wheelEvent, {
    //   passive: false,
    // });
    window.addEventListener("keyup", this.reset);
    window.addEventListener("blur", this.reset);
    window.addEventListener("mouseup", this.mouseup);
  },
  methods: {
    mouseup(event) {
      this.$store.commit("templateAddon/setMouseup", event);
    },
    // wheelEvent(event) {
    //   event.preventDefault();
    //   if (event.ctrlKey) {
    //     if (event.deltaY > 0) {
    //       zoom.call(this, this.stage.scale - 0.1);
    //     } else {
    //       zoom.call(this, this.stage.scale + 0.1);
    //     }
    //   }
    // },
    reset() {
      setShapeConfig.call(this, {
        lockAspectRatio: false,
        axis: "both",
      });
    },
  },
  /* 销毁组件移除事件 */
  destroyed() {
    // window.removeEventListener("wheel", this.wheelEvent);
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
      "selectedGroup"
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
}
</style>
