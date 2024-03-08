<template>
  <div class="component-group" v-if="data.selectedComponents.length > 0" @click.stop :key="data.id">
    <VueDraggable
      v-model:x="data.x"
      v-model:y="data.y"
      v-model:w="data.w"
      v-model:h="data.h"
      :scale="stageConfig.scale"
      :parent="`#${id}`"
      handles-border="none"
      handles-type="borders"
      :resizable="false"
      class="group-border"
    >
      <div class="mask" @mousedown="mousedown"></div>
      <SubComponents :children="data.selectedComponents" :parentId="id" />
    </VueDraggable>
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import { stageConfig } from '../../data/stage';
import { panel } from '../../right-sidebar/data';
import SubComponents from '../draggable/SubComponents.vue';
import type { DraggableGroup } from './data';

defineProps<{
  data: DraggableGroup;
  id: string;
}>();

const mousedown = () => {
  panel.value = 'group';
};
</script>

<style lang="scss" scoped>
.component-group {
  .group-border {
    outline: 1px solid var(--primary);
    border: none;
  }
  .mask {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 10;
  }
}
</style>
