<template>
  <div class="text-style flex gc-4 align-center" v-if="currentComponent">
    <div class="icon" :class="{ active: currentComponent.overflow }" @click="setOverflow">
      <EyeOutlined v-if="currentComponent.overflow" />
      <EyeInvisibleFilled v-else />
    </div>
    <div class="icon" :class="{ active: currentComponent.wrap }" @click="setWrap">
      <EnterOutlined />
    </div>
    <a-divider type="vertical" class="mx-8"></a-divider>
    <div
      class="icon"
      :class="{ active: currentComponent.decoration === 'line-through' }"
      @click="setDecoration('line-through')"
    >
      <StrikethroughOutlined />
    </div>
    <div
      class="icon"
      :class="{ active: currentComponent.decoration === 'underline' }"
      @click="setDecoration('underline')"
    >
      <UnderlineOutlined />
    </div>
    <div class="icon" :class="{ active: currentComponent.bold }" @click="setBold">
      <BoldOutlined />
    </div>
  </div>
</template>

<script setup lang="ts">
import { currentComponent } from '@/views/painter/data/components';
import {
  BoldOutlined,
  EnterOutlined,
  EyeInvisibleFilled,
  EyeOutlined,
  StrikethroughOutlined,
  UnderlineOutlined,
} from '@ant-design/icons-vue';

const setDecoration = (lineType: string) => {
  if (!currentComponent.value) return;
  if (currentComponent.value.decoration === lineType) {
    currentComponent.value.decoration = 'none';
  } else {
    currentComponent.value.decoration = lineType;
  }
};
const setBold = () => {
  if (!currentComponent.value) return;
  currentComponent.value.bold = !currentComponent.value.bold;
};

const setWrap = () => {
  if (!currentComponent.value) return;
  currentComponent.value.wrap = !currentComponent.value.wrap;
};

const setOverflow = () => {
  if (!currentComponent.value) return;
  currentComponent.value.overflow = !currentComponent.value.overflow;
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
    background-color: #f5f2f3;
    &:hover {
      background-color: #ebebeb;
    }
  }
  .active {
    background: var(--primary) !important;
    color: white;
  }
}
</style>
