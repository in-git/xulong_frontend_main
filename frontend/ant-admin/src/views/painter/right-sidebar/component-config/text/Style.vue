<template>
  <div class="text-style" v-if="currentComponent">
    <div
      class="icon"
      :class="{ active: currentComponent.decoration === 'decoration' }"
      @click="setDecoration"
    >
      <UnderlineOutlined />
    </div>
  </div>
</template>

<script setup lang="ts">
import { currentComponent } from '@/views/painter/data/components';
import { UnderlineOutlined } from '@ant-design/icons-vue';

const setDecoration = () => {
  if (!currentComponent.value) return;
  if (currentComponent.value.decoration === 'decoration') {
    currentComponent.value.decoration = '';
  } else {
    currentComponent.value.decoration = 'decoration';
  }
};
</script>

<style lang="scss" scoped>
.text-style {
  .icon {
    width: 24px;
    height: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border-radius: var(--radius);
    &:hover {
      background-color: #f5f2f3;
    }
  }
  .active {
    background: var(--primary) !important;
    color: white;
  }
}
</style>
