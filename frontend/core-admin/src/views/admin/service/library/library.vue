<template>
  <div class="flex h-100 p-8 gc-8">
    <Sidebar></Sidebar>
    <Content></Content>
  </div>
</template>

<script setup lang="ts">
import Content from "./content/Content.vue";
import Sidebar from "./sidebar/Sidebar.vue";
</script>

<style lang="scss" scoped></style>
