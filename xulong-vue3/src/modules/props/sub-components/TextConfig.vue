<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-dropdown
        class="px-2"
        :list="colorList"
        @onChange="onChange"
        title="背景颜色"
        v-model:value="currentShape.backgroundColor"
      ></x-dropdown>
      <x-dropdown
        @onChange="onChange"
        class="px-2"
        :list="colorList"
        title="字体颜色"
        v-model:value="currentShape.fontColor"
      ></x-dropdown>
      <x-checkbox @onChange="onChange" title="超出隐藏" v-model:value="currentShape.overflow"></x-checkbox>
      <x-checkbox @onChange="onChange" title="超出换行" v-model:value="currentShape.wrap"></x-checkbox>
      <x-checkbox @onChange="onChange" title="加粗" v-model:value="currentShape.bold"></x-checkbox>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { colorList } from "@/store/static/selection";
import { currentShape } from "@/store/static/shapes";
import { unredo } from "@/store/undo.redo";
import { watch, watchEffect } from "vue";

function onChange() {
  unredo.save();
}
watchEffect(() => {
  console.log("effect");
});
</script>

<style lang="scss" scoped>
</style>