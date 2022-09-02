<template>
  <div class="core flex px-2" v-hotkey="keyMap">
    <pannel></pannel>
    <Main></Main>
    <config></config>
    <contextmenu :list="contextmenu.list"></contextmenu>
  </div>
</template>

<script>
import "font-awesome/css/font-awesome.min.css";
import "@/assets/styles/anime.css";
import "./theme.css";
import pannel from "../service-components/pannel.vue";
import Main from "../service-components/main.vue";
import Config from "../service-components/config.vue";
import { setStage, zoom } from "../mixin/store";
import { mapGetters } from "vuex";
import Contextmenu from "../service-components/contextmenu.vue";
import { addEvent } from '../service-components/utils/dom';

export default {
  components: { pannel, Main, Config, Contextmenu },
  mounted() {
    this.$store.commit("app/CLOSE_SIDEBAR");
    window.addEventListener("wheel", this.wheelEvent, {
      passive: false,
    });
  },
  methods: {
    wheelEvent(event) {
      event.preventDefault();
      if (event.ctrlKey) {
        if (event.deltaY > 0) {
          zoom.call(this, this.stage.perspective - .8);
        } else {
          zoom.call(this, this.stage.perspective + .8);
        }
      }
    },
  },
  destroyed() {
    window.removeEventListener("wheel", this.wheelEvent);
  },
  computed: {
    ...mapGetters(["stage", "contextmenu"]),
    keyMap() {
      return {
        space: {
          keydown: () => {
            setStage.call(this, { draggable: true });
          },
          keyup: () => {
            setStage.call(this, { draggable: false });
          },
        },
        esc: () => {
          setStage.call(this, { draggable: false });
        },
      };
    },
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
