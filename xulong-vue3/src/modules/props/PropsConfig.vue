<template>
  <div class="px-4" v-show="currentShape.id">
    <!-- 多选对齐 -->
    <PositionAlign />
    <x-collapse title="基本配置" expand>
      <BaseInfo />
    </x-collapse>
    <!-- 动态组件 -->
    <DynamicComponent />


  </div>
</template>

<script setup lang="ts">
import BaseInfo from "./sub-components/BaseInfo.vue";
import { currentShape } from "@/store/static/shapes";
import PositionAlign from "./sub-components/PositionAlign.vue";
import DynamicComponent from "./sub-components/DynamicComponent.vue";
</script>

<style lang="scss" scoped></style>
