<template>
  <div v-show="visible" v-if="visible" class="file-selector flex flex-col">
    <HeadVue v-bind="$attrs" />
    <div class="flex-1 flex h-100">
      <SidebarVue />
      <ContentVue v-bind="$attrs" :max="max" />
    </div>
  </div>
</template>

<script setup lang="ts">
import ContentVue from "./content/Content.vue";
import HeadVue from "./head/Head.vue";
import SidebarVue from "./sidebar/Sidebar.vue";

withDefaults(
  defineProps<{
    visible: boolean | undefined;
    max?: number;
  }>(),
  {
    max: 1
  }
);
</script>

<style lang="scss" scoped>
.file-selector {
  position: fixed;
  top: calc(50% - 400px);
  left: calc(50% - 500px);
  width: 1000px;
  height: 800px;
  background: white;
  z-index: 100;
  border-radius: 4px;
  box-shadow: 0 0 15px #80808081;
}
</style>
