<template>
  <div class="component-group" v-if="data.selectedComponents.length > 0">
    <VueDraggable v-model:x="data.x" v-model:y="data.y" v-model:w="data.w" v-model:h="data.h">
      <VueDraggable
        v-for="(item, key) in data.selectedComponents"
        v-model:x="item.x"
        v-model:y="item.y"
        v-model:w="item.w"
        v-model:h="data.h"
        :draggable="false"
        :resizable="false"
        :key="key"
      ></VueDraggable>
    </VueDraggable>
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import type { DraggableGroup } from './data';

defineProps<{
  data: DraggableGroup;
}>();
</script>

<style lang="scss" scoped>
.component-group {
}
</style>
