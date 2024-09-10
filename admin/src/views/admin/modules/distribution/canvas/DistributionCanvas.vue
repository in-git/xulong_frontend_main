<template>
  <a-card class="canvas flex-1" :body-style="{ height: '100%', padding: '0' }">
    <div class="h-[100%] flex flex-col w-[100%] px-4">
      <div class="flex justify-between head p-4 items-center font-bold text-[1.5rem]">
        <div>预览图</div>
      </div>
      <div class="flex flex-1 justify-center items-center w-[100%] px-8">
        <a-steps direction="vertical" :current="1" :items="items"></a-steps>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
const description = 'This is a description.';

const items = [
  {
    title: '选择商品',
    description: '这是商品名称香蕉',
  },
  {
    title: '选择标签',
    description,
    subTitle: 'Left 00:00:08',
  },
  {
    title: '选择模板',
    description,
  },
];
</script>

<style lang="scss" scoped>
.canvas {
  box-shadow: none;
  border-radius: 0;
  border-top: none;
  border-bottom: none;
  min-width: 30vw;
  .head {
    border-bottom: 1px solid var(--border-color);
  }
}
</style>
