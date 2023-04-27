<template>
  <div>
    <x-collapse expand title="私有配置">
      <x-dropdown
        class="px-16"
        :list="colorList"
        title="线条颜色"
        v-model:value="currentShape.stroke"
      ></x-dropdown>
      <x-dropdown
        class="px-16"
        :list="colorList"
        title="背景颜色"
        v-model:value="currentShape.fill"
      ></x-dropdown>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { colorList } from "@/data/system/selection"
import { currentShape } from "@/data/bus/shapes";
</script>

<style lang="scss" scoped></style>
