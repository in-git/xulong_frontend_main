<template>
  <div>
    <x-list-item>
      <x-number-input title="x" v-model:value="currentShape.x"></x-number-input>
      <x-number-input title="y" v-model:value="currentShape.y"></x-number-input>

      <div class="flex flex-nowrap align-center">
        <x-number-input title="宽" v-model:value="currentShape.w"></x-number-input>
        <x-number-input title="高" v-model:value="currentShape.h"></x-number-input>
        <x-switch-icon
          :value="currentShape.lockAspectRatio"
          off="link"
          on="link-45deg"
          v-tooltip.top="'锁定宽高'"
          class="cursor-pointer"
          @click="currentShape.lockAspectRatio = !currentShape.lockAspectRatio"
        ></x-switch-icon>
      </div>
    </x-list-item>

    <x-list-item>
      <x-checkbox title="拖拽" v-model:value="currentShape.draggable"></x-checkbox>
      <x-checkbox title="调整" v-model:value="currentShape.resizable"></x-checkbox>
      <x-checkbox title="锁死" v-model:value="currentShape.lock"></x-checkbox>
    </x-list-item>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/store/static/shapes";
</script>

<style lang="scss" scoped></style>
