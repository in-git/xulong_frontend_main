<template>
  <div class="px-4" v-if="currentShape.id">
    <!-- 多选对齐 -->

    <Selection  v-if="mode" />
    <div v-else>
      <x-collapse title="基本配置" expand>
        <BaseInfo />
      </x-collapse>
      <!-- 动态组件 -->
      <DynamicComponent />
    </div>
  </div>
</template>

<script setup lang="ts">
import BaseInfo from "./sub-components/BaseInfo.vue";
import { currentShape, dragBoxConfig } from "@/store/static/shapes";

import DynamicComponent from "./sub-components/DynamicComponent.vue";
import { computed } from "vue";
import Selection from "./selection/SelectionConfig.vue"
const mode = computed(() => {
  return dragBoxConfig.value.show;
});
</script>

<style lang="scss" scoped></style>
