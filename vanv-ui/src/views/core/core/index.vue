<template>
  <div class="core flex px-2" v-hotkey="keyMap">
    <pannel></pannel>
    <Main></Main>
    <config></config>
  </div>
</template>

<script>
import "font-awesome/css/font-awesome.min.css";
import "@/assets/styles/anime.css";
import "./theme.css";
import pannel from "../service-components/pannel.vue";
import Main from "../service-components/main.vue";
import Config from "../service-components/config.vue";
import { setStage } from "../mixin/store";
import { mapGetters } from "vuex";

export default {
  components: { pannel, Main, Config },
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
        if (event.deltaY > 0 && this.stage.scale > 0.6) {
          setStage.call(this, { scale: (this.stage.scale -= 0.1) });
        } else if (this.stage.scale < 3) {
          setStage.call(this, { scale: (this.stage.scale += 0.1) });
        }
      }
    },
  },
  destroyed() {
    window.removeEventListener("wheel", this.wheelEvent);
  },
  computed: {
    ...mapGetters(["stage"]),
    keyMap() {
      return {
        space: {
          keydown: () => {
            console.log("space");
            setStage.call(this, { draggable: true });
          },
          keyup: () => {
            setStage.call(this, { draggable: false });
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
