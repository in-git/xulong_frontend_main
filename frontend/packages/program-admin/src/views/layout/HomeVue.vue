<template>
  <div class="home-vue flex gc-8">
    <div class="home-sidebar p-4">
      <HomeSidebar />
    </div>
    <div class="flex flex-col flex-1">
      <HomeContent />
    </div>
  </div>
</template>

<script setup lang="ts">
import HomeSidebar from "./HomeSidebar.vue";
import HomeContent from "./HomeContent.vue";
</script>

<style lang="scss" scoped>
.home-vue {
  padding: 16px;
  background-color: #eee;
  min-width: 1280px;
  height: 100vh;
  .home-sidebar {
    width: 320px;
    height: 100%;
    background-color: $dark;
    border-radius: $radius-lg;
  }
}
</style>
