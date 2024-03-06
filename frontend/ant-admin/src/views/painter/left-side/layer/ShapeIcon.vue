<template>
  <div class="shape-icon inline-flex flex-s">
    <img :src="getImage()" width="14" />
  </div>
</template>

<script setup lang="ts">
import type { ShapeType } from '../../types/types';
import { componentList } from '../data';

const props = defineProps<{
  type: ShapeType;
}>();

const getImage = (): string => {
  const target = componentList.find(e => {
    if (e.type === props.type) {
      return e;
    }
    return false;
  });
  if (target) {
    return target.image;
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
