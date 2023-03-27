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
          class="cursor-pointer"
          @click="currentShape.lockAspectRatio = !currentShape.lockAspectRatio"
        ></x-switch-icon>
      </div>
    </x-list-item>
    <x-list-item class="flex-wrap">
      <x-checkbox
        title="拖拽"
        v-model:value="currentShape.draggable"
      ></x-checkbox>
      <x-checkbox
        title="调整"
        v-model:value="currentShape.resizable"
      ></x-checkbox>
      <x-checkbox title="锁死" v-model:value="currentShape.lock"></x-checkbox>
    </x-list-item>
    <div>
      <x-checkbox
        title="边框"
        v-model:value="currentShape.hasBorder"
      ></x-checkbox>
      <x-checkbox
        title="出界"
        v-tooltip.top="'不建议关闭'"
        v-model:value="currentShape.parent"
      ></x-checkbox>
    </div>
    <hr />
    <div class="px-16 flex align-center">
      <x-button link title="更新这个组件的信息" :disabled="!enableUpdate">
        <span>组件更新</span>
        <x-icon name="cloud-upload"></x-icon>
      </x-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/data/bus/shapes";
import { ref, watch } from "vue";
const enableUpdate = ref(false);
watch(
  currentShape,
  () => {
    enableUpdate.value = true;
  },
  { deep: true }
);
</script>

<style lang="scss" scoped></style>
