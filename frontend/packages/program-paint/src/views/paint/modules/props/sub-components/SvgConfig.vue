<template>
   <x-collapse expand title="私有配置">
      <a-space fill direction="vertical">
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">线条颜色</div>
          <a-select
            :field-names="{ label: 'title' }"
            :options="colorList"
            v-model="currentShape.stroke"
            style="width: 120px"
            size="mini"
          ></a-select>
        </a-space>

        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">背景颜色</div>
          <a-select
            :field-names="{ label: 'title' }"
            :options="colorList"
            v-model="currentShape.fill"
            style="width: 120px"
            size="mini"
          ></a-select>
        </a-space>
      </a-space>
    </x-collapse>
</template>

<script setup lang="ts">
import { colorList } from "@/data/system/selection";
import { currentShape } from "@/data/bus/shapes";
</script>

<style lang="scss" scoped></style>
