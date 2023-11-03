<template>
  <div
    class="list-item align-center"
    :class="klass"
    :style="{ borderRadius: radius }"
  >
    <slot></slot>
  </div>
</template>

<script setup lang="ts">
  import { filterBoolean } from '@/utils/utils';
  import { computed } from 'vue';

  const props = defineProps({
    disabled: Boolean,
    hasBorder: Boolean,
    active: Boolean,
    radius: String,
    pointer: Boolean,
  });
  const klass = computed(() => {
    return [
      filterBoolean(props.disabled, 'list-item-disabled'),
      filterBoolean(props.hasBorder, 'list-item-border'),
      filterBoolean(props.active, 'list-item-active'),
      filterBoolean(props.pointer, 'cursor-pointer'),
    ];
  });
</script>

<script lang="ts">
  export default {
    name: 'XListItem',
  };
</script>

<style lang="scss" scoped>
  .list-item {
    line-height: $item-height;
    font-size: 12px;
    white-space: initial;
    border: 1px solid transparent;
    border: 1px solid transparent;
  }
  .list-item-disabled {
    opacity: 0.5;
    user-select: none;
    cursor: not-allowed;
    pointer-events: none !important;
  }
  .list-item-border {
    border-bottom: 1px solid #eee;
  }
  .list-item-active {
    background-color: $primary;
    color: white;
  }
</style>
