<template>
  <div
    v-draggable="true"
    class="x-drag h-100 w-100"
    data-shape="drag"
    :class="{ active: dragActive === id }"
    @click="dragActive = id"
  >
    <DragHeader class="px-16" v-bind="$attrs" :title="title"></DragHeader>
    <div class="drag-content">
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { nanoid } from 'nanoid';
  import { ref } from 'vue';
  import { dragActive } from '.';
  import DragHeader from './header.vue';

  const id = ref(nanoid());
  const props = defineProps({
    title: String,
  });
</script>

<script lang="ts">
  export default {
    name: 'XDrag',
  };
</script>

<style lang="scss" scoped>
  .x-drag {
    position: absolute;
    box-shadow: 0 0 25px #80808065;
    border-radius: $radius-small;
    background-color: white;
    border: 1px solid transparent;
    .drag-content {
      border-bottom-left-radius: $radius-small;
      border-bottom-right-radius: $radius-small;
      height: calc(100% - $header-height);
    }
  }
  .active {
    z-index: 100;
  }
</style>
