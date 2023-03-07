<template>
  <div class="home-vue flex gc-4">
    <HomeSidebar />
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
  background-color: #f8f8f8;
  min-width: 1280px;
  height: 100vh;
}
</style>
