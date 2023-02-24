<template>
  <div>
    <x-list-item>
      <x-number-input title="x" v-model:value="currentShape.x"></x-number-input>
      <x-number-input title="y" v-model:value="currentShape.y"></x-number-input>

      <div class="flex flex-nowrap align-center">
        <x-number-input
          title="宽"
          v-model:value="currentShape.w"
        ></x-number-input>
        <x-number-input
          title="高"
          v-model:value="currentShape.h"
        ></x-number-input>
        <x-switch-icon
          :value="currentShape.lockAspectRatio"
          off="link"
          on="link-45deg"
          v-tooltip.top="'锁定宽高'"
          @click="currentShape.lockAspectRatio = !currentShape.lockAspectRatio"
        ></x-switch-icon>
      </div>
    </x-list-item>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/store/static/shapes";
</script>

<style lang="scss" scoped></style>
