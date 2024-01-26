<template>
  <div class="flex h-100">
    <Sidebar></Sidebar>
    <Content></Content>
  </div>
</template>

<script setup lang="ts">
import { provide, ref } from "vue";
import Content from "./content/Content.vue";
import Sidebar from "./sidebar/Sidebar.vue";
import { ITree } from "./types";

const current = ref<ITree>({
  title: "",
  id: "",
  children: [],
  data: {
    url: "",
    type: "video"
  }
});

provide("tree", current);
</script>

<style lang="scss" scoped></style>
