<template>
  <div class="shape-icon inline-flex flex-s">
    <img :src="getImage()" width="14" />
  </div>
</template>

<script setup lang="ts">
import textPng from '../../assets/text.png';
import type { ShapeType } from '../../types/types';
import { componentList, dynamicComponentList } from '../data';
const props = defineProps<{
  type: ShapeType;
}>();

const getImage = (): string => {
  const target = dynamicComponentList.concat(componentList).find(e => {
    if (e.type === props.type) {
      return e;
    }
    return false;
  });
  if (target) {
    return target.image;
  }
  if (props.type === 'd-text') {
    return textPng;
  }
  return '';
};
</script>

<style lang="scss" scoped>
.shape-icon {
  border: 1px solid #eee;
  width: 20px;
  height: 20px;
}
</style>
