<template>
  <div class="layer">
    <a-empty v-if="currentStage.components && currentStage.components.length === 0"></a-empty>
    <template v-else>
      <ul name="list" ref="layerRef">
        <li
          v-for="item in sortArr"
          :class="{ active: currentComponent?.id === item.id }"
          class="flex gc-4 align-center justify-between mb-4"
          @click="selectLayer(item)"
          :id="`layer-${item.id}`"
          :key="item.z"
        >
          <div class="flex gc-6 align-center">
            <ShapeIcon :type="item.type!"></ShapeIcon>
            <div class="ml-8">{{ item.type }}</div>
          </div>
          <div class="flex action gc-4">
            <Icon size="12px" @on-click="toTop(item.id)" padding="6px">
              <ToTopOutlined />
            </Icon>
            <Icon size="12px" @on-click="toBottom(item.id)" padding="6px">
              <VerticalAlignBottomOutlined />
            </Icon>
            <Icon size="12px" color="var(--red)" @on-click="deleteShape(item.id)" padding="6px">
              <DeleteFilled></DeleteFilled>
            </Icon>
          </div>
        </li>
      </ul>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ToTopOutlined, VerticalAlignBottomOutlined } from '@ant-design/icons-vue';
import { useCloned } from '@vueuse/core';
import { deleteShape, toBottom, toTop } from '../../data/actions';
import { currentComponent, currentStage } from '../../data/components';
import { panel } from '../../right-sidebar/data';
import type { DraggableProps } from '../../types/types';
import ShapeIcon from './ShapeIcon.vue';

const selectLayer = (item: DraggableProps) => {
  currentComponent.value = item;
  panel.value = 'component';
};

const sortArr = computed(() => {
  return useCloned(currentStage.value?.components || []).cloned.value.sort(
    (a: DraggableProps, b: DraggableProps) => {
      return b.z - a.z;
    },
  );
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
      .action {
        opacity: 1;
        color: #444;
      }
    }
  }
  li.active {
    border: 1px solid var(--primary);
    background: #f8f8f8;
    div {
      color: var(--primary);
    }
  }
  .action {
    opacity: 0;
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
