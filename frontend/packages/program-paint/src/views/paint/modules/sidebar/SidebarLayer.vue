<template>
  <div class="sidebar-layers">
    <ul>
      <li
        v-for="item in comList"
        :key="item.id"
        class="flex justify-between px-16 cursor-pointer align-center text-nowrap"
        :class="{ active: selectSet.has(item.id) }"
        @mousedown="selectItem(item)"
        @mouseenter="item.showIcon = true"
        @mouseleave="item.showIcon = false"
      >
        <div>
          <x-icon :name="item.icon" class="mr-2"></x-icon>
          {{ item.type }}-{{ item.z }}
        </div>
        <div v-show="item.showIcon" class="flex align-center">
          <x-icon
            name="arrow-bar-up"
            :v-show="getMaxIndex() !== item.z"
            @click="moveUp(item.z)"
          ></x-icon>
          <x-icon name="arrow-bar-down" @click="moveDown(item.z)"></x-icon>

          <x-icon
            :name="item.show ? 'eye' : 'eye-slash'"
            @click="toggleById(item.id)"
          ></x-icon>
          <IconDelete @click="deleteShapeById(item.id)"></IconDelete>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
  import { IShapeProps } from '@/interface/shape/IShape';
  import {
    deleteShapeById,
    getMaxIndex,
    moveDown,
    moveUp,
    toggleById,
  } from '@/store/events/shape.actions';
  import { addIdInSet, selectSet, shapeList } from '@/data/bus/shapes';
  import { computed } from 'vue';
  import XIcon from '@/components/icons/index.vue';
  /* 从外部引入  */

  /**
   * 注释: 选择图层时触发，点击需要激活对应的组件
   *
   * */
  type ShapConfigType = IShapeProps & { [key: string]: any };
  const selectItem = (item: ShapConfigType) => {
    addIdInSet(item);
  };

  const comList = computed(() => {
    return shapeList.value;
  });
</script>

<style lang="scss" scoped>
  .sidebar-layers {
    ul {
      height: calc(100vh - 72px);
      overflow-y: auto;
    }
    li {
      line-height: 32px;
      border: 1px solid transparent;
      margin-bottom: 1px;
      color: var(--color-text-1);
      background: var(--color-bg-3);
      &:hover {
        border: 1px solid $primary;
      }
    }
    li.active {
      color: var(--color-text-1);
      background: var(--color-primary-light-2);
      border: 1px solid transparent;
    }
  }
</style>
