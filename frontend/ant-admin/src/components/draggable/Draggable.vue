<template>
  <VueDraggable
    :w="w"
    :h="h"
    :z="z"
    v-model:x="x"
    v-model:y="y"
    :resizable="resizable"
    drag-handle=".drag-header"
    @dragstop="dragstop"
    @mousedown="toTop"
  >
    <div class="drag-header flex justify-between align-center">
      <div>{{ title }}</div>
      <div>
        <Icon @click.stop="close" background="#333">
          <CloseOutlined />
        </Icon>
      </div>
    </div>
    <div class="drag-content">
      <slot></slot>
    </div>
  </VueDraggable>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { win } from '@/data/config/window';
import VueDraggable from 'draggable-resizable-vue3';

const emit = defineEmits(['close']);
const props = withDefaults(
  defineProps<{
    w?: number;
    h?: number;
    title: string;
    z?: number;
    id?: string;
    resizable?: boolean;
  }>(),
  {
    w: 800,
    h: 600,
    resizable: false,
  },
);

const toTop = () => {
  win.value.filter(e => {
    e.z = 0;
    if (e.id === props.id) {
      e.z = 100;
    }
  });
};
const close = () => {
  emit('close');
};
const x = ref(window.innerWidth / 2 - props.w / 2);
const y = ref(window.innerHeight / 2 - props.h / 2);
const maxHeight = window.innerHeight;

const dragstop = () => {
  if (y.value < 0) {
    y.value = 0;
  }
  if (y.value > maxHeight - 100) {
    y.value = maxHeight - 100;
  }
};
</script>

<style lang="scss" scoped>
$hh: 42px;
.drv {
  border: 1px solid #eee;
  box-shadow: 0 0 25px #a0a0a065;
  border-radius: 4px;
  overflow: hidden;
}
.drag-header {
  padding: 0 12px;
  cursor: move;
  background: #001529;
  height: 40px !important;
  color: wheat;
  border-bottom: 1px solid rgb(179, 208, 218);
}
.drag-content {
  height: calc(100% - 40px);
  line-height: initial;
  position: relative;
}
</style>
