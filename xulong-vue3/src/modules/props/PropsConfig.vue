<template>
  <div class="px-4" v-show="currentShape.id">
    <!-- 多选对齐 -->
    <PositionAlign />
    <x-collapse title="基本配置" expand>
      <BaseInfo />
    </x-collapse>
    <!-- 动态组件 -->
    <DynamicComponent />

    <!-- 文本高级配置 -->
    <TextAdvance v-if="showTextAdvance" />
  </div>
</template>

<script setup lang="ts">
import BaseInfo from "./sub-components/BaseInfo.vue";
import { currentShape } from "@/store/static/shapes";
import PositionAlign from "./sub-components/PositionAlign.vue";
import DynamicComponent from "./sub-components/DynamicComponent.vue";
import TextAdvance from "./config-plugin/TextAdvance.vue";
import { showTextAdvance } from "./bus";
</script>

<style lang="scss" scoped></style>
