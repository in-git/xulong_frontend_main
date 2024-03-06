<template>
  <div class="layer">
    <a-empty v-if="currentStage.components && currentStage.components.length === 0"></a-empty>
    <template v-else>
      <TransitionGroup name="list" ref="layerRef">
        <li
          v-for="item in sortArr"
          :class="{ active: currentComponent?.id === item.id }"
          class="flex gc-4 align-center justify-between mb-4"
          @click="selectLayer(item)"
          :id="`layer-${item.id}`"
          :draggable="true"
          @dragstart="dragstart(item)"
          @drop="drop(item)"
          @dragover="e => e.preventDefault()"
          :key="item.z"
        >
          <div class="flex gc-6 align-center">
            <ShapeIcon :type="item.type!"></ShapeIcon>
            <div class="ml-8">
              {{ item.type }}
            </div>
          </div>
          <div>
            {{ item.z }}
          </div>
        </li>
      </TransitionGroup>
    </template>
  </div>
</template>

<script setup lang="ts">
import { currentComponent, currentStage } from '../../data/components';
import { panel } from '../../right-sidebar/data';
import type { DraggableProps } from '../../types/types';
import ShapeIcon from './ShapeIcon.vue';

const layerRef = ref();

let dragData: DraggableProps | undefined = undefined;

const dragstart = (item: DraggableProps) => {
  dragData = item;
};
const drop = (item: DraggableProps) => {
  console.log('drop');
  if (currentStage.value.components && dragData) {
    const item1 = currentStage.value.components.indexOf(item);
    const item2 = currentStage.value.components.indexOf(dragData);
    let temp: any = currentStage.value.components[item1].z;
    currentStage.value.components[item1].z = currentStage.value.components[item2].z;
    currentStage.value.components[item2].z = temp;

    console.log(currentStage.value.components);
  }
};

const selectLayer = (item: DraggableProps) => {
  currentComponent.value = item;
  panel.value = 'component';
};

const sortArr = computed(() => {
  return currentStage.value.components?.sort((a: DraggableProps, b: DraggableProps) => {
    return a.z - b.z;
  });
});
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
.list-enter-active,
.list-leave-active {
  transition: all 0.5s ease;
}
.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
