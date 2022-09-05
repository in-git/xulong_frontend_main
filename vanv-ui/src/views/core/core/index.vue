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
import { setShapeConfig, setStage, zoom } from "../mixin/store";
import { mapGetters } from "vuex";
import Contextmenu from "../service-components/contextmenu.vue";

export default {
  components: { pannel, Main, Config, Contextmenu },
  mounted() {
    this.$store.commit("app/CLOSE_SIDEBAR");
    window.addEventListener("wheel", this.wheelEvent, {
      passive: false,
    });
    window.addEventListener("keyup", this.reset);
    window.addEventListener("blur", this.reset);
  },
  methods: {
    wheelEvent(event) {
      event.preventDefault();
      if (event.ctrlKey) {
        if (event.deltaY > 0) {
          zoom.call(this, this.stage.scale - 0.1);
        } else {
          zoom.call(this, this.stage.scale + 0.1);
        }
      }
    },
    reset() {
      console.log("up");
      setShapeConfig.call(this, {
        axis: "both",
      });
    },
  },
  destroyed() {
    window.removeEventListener("wheel", this.wheelEvent);
    window.removeEventListener("mouseup", this.mouseup);
  },
  computed: {
    ...mapGetters(["stage", "contextmenu", "active"]),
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
        shift: {
          keydown: () => {
            console.log("keydown");
            let { x } = this.active;
            setShapeConfig.call(this, {
              axis: "x",
              x,
            });
          },
        },
        alt: {
          keydown: () => {
            setShapeConfig.call(this, {
              axis: "y",
            });
          },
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
