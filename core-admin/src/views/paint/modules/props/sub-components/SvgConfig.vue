<template>
  <x-collapse expand :title="t['私有配置']">
    <a-space fill direction="vertical">
      <a-space class="flex justify-between px-4" fill>
        <div class="text-[12px] text-gray-500 text-nowrap">{{ t["线条颜色"] }}</div>
        <a-select
          v-model="currentShape.stroke"
          :field-names="{ label: 'title' }"
          :options="colorList"
          style="width: 120px"
        ></a-select>
      </a-space>

      <a-space class="flex justify-between px-4" fill>
        <div class="text-[12px] text-gray-500 text-nowrap">{{ t["背景颜色"] }}</div>
        <a-select
          v-model="currentShape.fill"
          :field-names="{ label: 'title' }"
          :options="colorList"
          style="width: 120px"
        ></a-select>
      </a-space>
    </a-space>
  </x-collapse>
</template>

<script setup lang="ts">
import { currentShape } from "@/data/bus/shapes";
import { colorList } from "@/data/system/selection";
import XCollapse from "@/views/paint/components/XCollapse.vue";
const t = translate("模板模块");
</script>

<style lang="scss" scoped></style>
