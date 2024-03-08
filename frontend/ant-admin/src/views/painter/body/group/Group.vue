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
      <SubComponents :children="data.selectedComponents" :id="id" />
    </VueDraggable>
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import { stageConfig } from '../../data/stage';
import SubComponents from '../draggable/SubComponents.vue';
import type { DraggableGroup } from './data';

const props = defineProps<{
  data: DraggableGroup;
  id: string;
}>();

console.log(props.id);
</script>

<style lang="scss" scoped>
.component-group {
  .group-border {
    outline: 1px solid var(--primary);
    border: none;
  }
}
</style>
