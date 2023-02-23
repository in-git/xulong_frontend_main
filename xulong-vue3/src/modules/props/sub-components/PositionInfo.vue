<template>
  <div>
    <x-list-item>
      <x-number-input title="x" v-model:value="currentShape.x"></x-number-input>
      <x-number-input title="y" v-model:value="currentShape.y"></x-number-input>
      <x-number-input
        title="宽"
        v-model:value="currentShape.w"
      ></x-number-input>
      <x-number-input
        title="高"
        v-model:value="currentShape.h"
      ></x-number-input>
    </x-list-item>
    <x-list-item> </x-list-item>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/store/shapes";
</script>

<style lang="scss" scoped></style>
