<template>
  <div class="px-16" v-if="currentShape.id">
    <!-- 多选对齐 -->

    <Selection v-if="mode" />
    <div v-else class="overflow">
      <x-collapse :title="t['基本配置']" :expand=false>
        <BaseInfo />
      </x-collapse>
      <!-- 动态组件 -->
      <DynamicComponent />
    </div>
  </div>
</template>

<script setup lang="ts">
import BaseInfo from "./sub-components/BaseInfo.vue";
import { currentShape, dragBoxConfig } from "@/data/bus/shapes";
const t = translate("模板模块");
import DynamicComponent from "./sub-components/DynamicComponent.vue";
import { computed } from "vue";
import Selection from "./selection/SelectionConfig.vue";
import translate from "@/hook/useTranslate";
const mode = computed(() => {
  return dragBoxConfig.value.show;
});
</script>

<style lang="scss" scoped>
.overflow {
  max-height: 860px;
  overflow-y: auto;
}
</style>
