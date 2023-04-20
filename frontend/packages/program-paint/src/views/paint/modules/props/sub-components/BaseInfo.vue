<template>
  <div>
    <div>
      <a-space size="small" direction="vertical" fill style="line-height: 22px">
        <a-space size="large" fill>
          <a-input-number size="mini" v-model="currentShape.x">
            <template #prefix>
              <span class="text-12 text-999">x</span>
            </template>
          </a-input-number>
          <a-input-number size="mini" v-model="currentShape.y">
            <template #prefix>
              <span class="text-12 text-999">y</span>
            </template>
          </a-input-number>
        </a-space>
        <a-space size="large" fill>
          <a-input-number size="mini" v-model="currentShape.w">
            <template #prefix>
              <span class="text-12 text-999">宽</span>
            </template>
          </a-input-number>
          <a-input-number size="mini" v-model="currentShape.h">
            <template #prefix>
              <span class="text-12 text-999">高</span>
            </template>
          </a-input-number>
        </a-space>
      </a-space>
    </div>
    <a-divider class="mb-12"></a-divider>
    <div>
      <a-space size="mini" wrap class="w-100">
        <a-checkbox v-model="currentShape.lockAspectRatio">
          <span class="text-12 text-999 text-nowrap">锁定宽高</span>
        </a-checkbox>
        <a-checkbox v-model="currentShape.lock">
          <span class="text-12 text-999">锁死</span>
        </a-checkbox>
        <a-checkbox v-model="currentShape.resizable">
          <span class="text-12 text-999">调整</span>
        </a-checkbox>
        <a-checkbox v-model="currentShape.draggable">
          <span class="text-12 text-999">拖拽</span>
        </a-checkbox>
        <a-checkbox v-model="currentShape.hasBorder">
          <span class="text-12 text-999">边框</span>
        </a-checkbox>
        <a-checkbox v-model="currentShape.parent">
          <span class="text-12 text-999">出界</span>
        </a-checkbox>
      </a-space>
    </div>
    <div>
      <a-button size="mini" :disabled="!enableUpdate">
        <IconRefresh />
        <span>组件更新</span>
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/data/bus/shapes";
import { IconRefresh } from "@arco-design/web-vue/es/icon";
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
