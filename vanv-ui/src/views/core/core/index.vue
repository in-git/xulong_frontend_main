<template>
  <div class="core flex px-2">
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
export default {
  components: { pannel, Main, Config },
  mounted() {
    this.$store.commit("app/CLOSE_SIDEBAR");
    window.addEventListener("wheel", this.cancelEvent, {
      passive: false,
    });
  },
  methods: {
    cancelEvent(event) {
      event.preventDefault();
    },
  },
  destroyed() {
    console.log("run");
    window.removeEventListener("wheel", this.cancelEvent);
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
