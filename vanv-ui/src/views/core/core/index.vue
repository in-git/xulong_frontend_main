<template>
  <div class="core flex px-2">
    <pannel></pannel>
    <Main></Main>
    <config></config>
  </div>
</template>

<script>
import "font-awesome/css/font-awesome.min.css";
import "@/assets/styles/anime.css"
import "./theme.css"
import pannel from "../service-components/pannel.vue";
import Main from "../service-components/main.vue";
import Config from "../service-components/config.vue";
export default {
  components: { pannel, Main, Config },
};
</script>

<style lang="scss" scoped>
.core {
  font-size: 12px;
  color: #333;
  height: calc(100vh - 96px);
  overflow: hidden;
  background-color: #f8f8f8;
  user-select: none;
}
</style>
