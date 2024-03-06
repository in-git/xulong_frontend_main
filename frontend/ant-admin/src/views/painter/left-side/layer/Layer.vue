<template>
  <div class="layer">
    <a-empty v-if="currentStage.components && currentStage.components.length === 0"></a-empty>
    <ul v-else ref="layerRef">
      <li
        v-for="item in currentStage.components"
        :class="{ active: currentComponent?.id === item.id }"
        class="flex gc-4 align-center justify-between"
        @click="selectLayer(item)"
      >
        <ShapeIcon :type="item.type!"></ShapeIcon>
        <div class="ml-8">
          {{ item.type }}
        </div>
        <div>
          {{ item.z }}
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { useSortable } from '@vueuse/integrations/useSortable';
import { currentComponent, currentStage } from '../../data/components';
import { panel } from '../../right-sidebar/data';
import type { DraggableProps } from '../../types/types';
import ShapeIcon from './ShapeIcon.vue';

const layerRef = ref();

onMounted(() => {
  nextTick(() => {
    if (currentStage.value.components) {
      useSortable(layerRef, currentStage.value.components, { animation: 200 });
    }
  });
});
const selectLayer = (item: DraggableProps) => {
  currentComponent.value = item;
  panel.value = 'component';
};
</script>

<style lang="scss" scoped>
.layer {
  li {
    line-height: 28px;
    padding: 4px 12px;
    cursor: pointer;
    border-radius: var(--radius);
    border: 1px solid transparent;
    &:hover {
      background: #f5f2f3;
    }
  }
  li.active {
    border: 1px solid var(--primary);
    background: #f8f8f8;
    div {
      color: var(--primary);
    }
  }
}
</style>
