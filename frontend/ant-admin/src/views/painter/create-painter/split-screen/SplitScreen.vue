<template>
  <div class="split-screen">
    <div v-for="item in screenTypes" :key="item.type" class="grid-container" :class="item.type">
      <div class="grid-item" v-for="v in item.count" :key="v"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
const screenTypes = [
  {
    count: 1,
    type: 'normal',
    stage: {},
  },
  {
    count: 2,
    type: 'horizontal',
    stage: {},
  },
  {
    count: 2,
    type: 'vertical',
    stage: {},
  },
];

const splitFunction = [
  {
    type: 'horizontal',
  },
];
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
.horizontal {
}
.vertical {
  grid-template-columns: 1fr 1fr;
}
</style>
