<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-dropdown
        class="px-2"
        :list="colorList"
        title="背景颜色"
        v-model:value="currentShape.bgcolor"
      ></x-dropdown>
      <x-dropdown
        class="px-2"
        :list="colorList"
        title="边框颜色"
        v-model:value="currentShape.borderColor"
      ></x-dropdown>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { colorList } from "@/store/static/selection";
import { currentShape } from "@/store/static/shapes";
</script>

<style lang="scss" scoped></style>
