<template>
  <div class="px-4" v-show="currentShape.id">
    <!-- 多选对齐 -->
    <PositionAlign />
    <x-collapse title="基本配置" expand>
      <PositionInfo />
    </x-collapse>
    <!-- 动态组件 -->
    <DynamicComponent />
  </div>
</template>

<script setup lang="ts">
import PositionInfo from "./sub-components/PositionInfo.vue";

import { currentShape } from "@/store/static/shapes";
import PositionAlign from "./sub-components/PositionAlign.vue";
import DynamicComponent from "./sub-components/DynamicComponent.vue";
</script>

<style lang="scss" scoped></style>
