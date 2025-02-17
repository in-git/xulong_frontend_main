<template>
  <div>
    <a-space size="large" fill>
      <a-input-number v-model.number="currentShape.x" :min="0" size="mini">
        <template #prepend>
          <span class="text-[12px] text-gray-500">X</span>
        </template>
      </a-input-number>
      <a-input-number v-model="currentShape.y" :min="0" size="mini">
        <template #prepend>
          <span class="text-[12px] text-gray-500">Y</span>
        </template>
      </a-input-number>
    </a-space>

    <a-space fill class="my-8">
      <a-input-number v-model="currentShape.w" :min="0" size="mini">
        <template #prepend>
          <span class="text-[12px] text-gray-500">W</span>
        </template>
      </a-input-number>
      <a-input-number v-model="currentShape.h" :min="0" size="mini">
        <template #prepend>
          <span class="text-[12px] text-gray-500">H</span>
        </template>
      </a-input-number>
      <div>
        <a-input-number v-model="currentShape.z">
          <template #prepend>
            <span class="text-[12px] text-gray-500">Z</span>
          </template>
        </a-input-number>
      </div>
    </a-space>

    <div>
      <a-checkbox v-model="currentShape.lockAspectRatio">
        <span class="text-[12px] text-gray-500 text-nowrap">{{ t["宽高比"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.lock">
        <span class="text-[12px] text-gray-500">{{ t["禁用"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.resizable">
        <span class="text-[12px] text-gray-500">{{ t["缩放"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.draggable">
        <span class="text-[12px] text-gray-500">{{ t["拖拽"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.hasBorder">
        <span class="text-[12px] text-gray-500">{{ t["边框"] }}</span>
      </a-checkbox>
      <!-- <a-checkbox v-model="currentShape.parent">
        <span class="text-[12px] text-gray-500">{{ t["出界"] }}</span>
      </a-checkbox> -->
    </div>
  </div>

  <div>
    <!-- <a-button  :disabled="!enableUpdate">
      <IconRefresh />
      <span>{{ t["更新"] }}</span>
    </a-button> -->
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/data/bus/shapes";

const t = translate("模板模块");
</script>

<style lang="scss" scoped>
.check-box {
  width: 50%;
  flex-basis: 50%;
}
</style>
