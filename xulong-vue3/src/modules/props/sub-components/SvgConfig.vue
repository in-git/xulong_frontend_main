<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-dropdown
        class="px-2"
        :list="colorList"
        title="线条颜色"
        v-model:value="currentShape.config.stroke"
      ></x-dropdown>
      <x-dropdown
        class="px-2"
        :list="colorList"
        title="背景颜色"
        v-model:value="currentShape.config.fill"
      ></x-dropdown>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { colorList } from "@/store/static/selection";
import { currentShape } from "@/store/static/shapes";
</script>

<style lang="scss" scoped></style>
