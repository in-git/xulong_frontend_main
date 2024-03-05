<template>
  <div class="split-screen">
    <div
      v-for="item in screenTypes"
      :key="item.type"
      class="grid-container"
      :class="[item.type, { active: currentType === item.type }]"
    >
      <div class="grid-item" @click="selectScreen(item)" v-for="v in item.count" :key="v"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { screenTypes, type ScreenType } from './data';

const emit = defineEmits(['select']);
const currentType = ref<string>('');
const selectScreen = (item: ScreenType) => {
  currentType.value = item.type;
  emit('select', item);
};
</script>

<style lang="scss" scoped>
.split-screen {
  display: flex;
  gap: 8px;
}
.grid-container {
  display: grid;
  width: 100px;
  height: 60px;
  border: 1px solid #aaa;
  border-radius: var(--radius);
  overflow: hidden;
  .grid-item {
    background-color: #f5f2f3;
    cursor: pointer;
  }
  .grid-item:nth-child(1) {
    background: #f5f2f3;
  }
  .grid-item:nth-child(2) {
    background: #c9e1fc;
  }
  .grid-item:nth-child(3) {
    background: #89a3c0;
  }
}
.active {
  border: 1px solid var(--primary);
}
.vertical {
  grid-template-columns: 1fr 1fr;
}
</style>
