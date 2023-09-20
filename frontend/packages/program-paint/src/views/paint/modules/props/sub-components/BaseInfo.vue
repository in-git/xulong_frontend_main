<template>
  <div class="mt-8 flex gc-8">
    <a-space size="small" direction="vertical" fill>
      <a-space size="large" fill>
        <a-input-number
          size="mini"
          :min="0"
          v-model="currentShape.x"
          style="width: 80px"
        >
          <template #prefix>
            <span class="text-12 text-999">x</span>
          </template>
        </a-input-number>
        <a-input-number
          size="mini"
          :min="0"
          v-model="currentShape.y"
          style="width: 80px"
        >
          <template #prefix>
            <span class="text-12 text-999">y</span>
          </template>
        </a-input-number>
      </a-space>
      <a-space size="large" fill>
        <a-input-number
          size="mini"
          :min="0"
          v-model="currentShape.w"
          style="width: 80px"
        >
          <template #prefix>
            <span class="text-12 text-999">{{ t["宽"] }}</span>
          </template>
        </a-input-number>
        <a-input-number
          size="mini"
          :min="0"
          v-model="currentShape.h"
          style="width: 80px"
        >
          <template #prefix>
            <span class="text-12 text-999">{{ t["高"] }}</span>
          </template>
        </a-input-number>
      </a-space>
    </a-space>

    <div class="w-100 flex gc-2 text-nowrap flex-wrap check-box">
      <a-checkbox v-model="currentShape.lockAspectRatio">
        <span class="text-12 text-999 text-nowrap">{{ t["宽高比"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.lock">
        <span class="text-12 text-999">{{ t["禁用"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.resizable">
        <span class="text-12 text-999">{{ t["缩放"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.draggable">
        <span class="text-12 text-999">{{ t["拖拽"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.hasBorder">
        <span class="text-12 text-999">{{ t["边框"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.parent">
        <span class="text-12 text-999">{{ t["出界"] }}</span>
      </a-checkbox>
    </div>
  </div>

  <div>
    <!-- <a-button size="mini" :disabled="!enableUpdate">
      <IconRefresh />
      <span>{{ t["更新"] }}</span>
    </a-button> -->
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/data/bus/shapes";
import translate from "@/hook/useTranslate";
import { IconRefresh } from "@arco-design/web-vue/es/icon";
import { ref, watch } from "vue";
const enableUpdate = ref(false);

const t = translate("模板模块");
watch(
  currentShape,
  () => {
    enableUpdate.value = true;
  },
  { deep: true }
);
</script>

<style lang="scss" scoped>
.check-box{
  width: 50%;
  flex-basis: 50%;
}
</style>
