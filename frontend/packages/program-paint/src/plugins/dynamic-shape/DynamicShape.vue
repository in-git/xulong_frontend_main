<template>
  <x-drag
    v-if="dynamicShapeConfig"
    class="dynamic-text"
    title="动态字段"
    @onClose="dynamicShapeConfig = false"
  >
    <DynamicShapeContainer />
  </x-drag>
</template>

<script setup lang="ts">
  import DynamicShapeContainer from '@/views/paint/modules/sidebar/DynamicShapeContainer.vue';
  import { onMounted, ref } from 'vue';
  import { listField } from '@/api/service/field/field';
  import XDrag from '@/components/drag/index.vue';
  import { dynamicShapeConfig } from '.';

  const filedList = ref([] as Array<any>);
  onMounted(async () => {
    const fields = await listField();
    if (fields.code === 200) {
      filedList.value = fields.rows;
    }
  });
</script>

<style lang="scss" scoped>
  .dynamic-text {
    width: 300px;
    height: 400px;
    background-color: white;
    right: 20%;
    top: 40%;
    .text-button {
      border: 1px solid #eee;
    }
    ul.filed-list {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(80px, 1fr));
      li {
        text-align: center;
        line-height: $item-height;
        white-space: nowrap;
      }
    }
    .image-item {
      border: 1px solid transparent;
      padding: 8px;
      &:hover {
        border: 1px solid #eee;
      }
    }
  }
</style>
