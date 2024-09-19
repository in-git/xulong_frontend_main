<template>
  <a-layout style="min-height: 100vh">
    <a-layout>
      <a-layout-header style="background-color: #fff" class="px-8">
        <HeadVue></HeadVue>
      </a-layout-header>
      <a-layout-content>
        <RouterView />
      </a-layout-content>
      <a-layout-footer style="text-align: center">cest</a-layout-footer>
    </a-layout>
  </a-layout>
</template>
<script lang="ts" setup>
import HeadVue from './head/Head.vue';
</script>
<style scoped lang="scss">
.logo {
  background: #acabab;
  height: 60px;
}
</style>
