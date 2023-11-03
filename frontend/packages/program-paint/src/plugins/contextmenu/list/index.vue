<template>
  <div
    class="in-list"
    :style="style"
    :class="klass"
    :draggable="draggable"
    @click="selectItem"
  >
    <div
      class="list-item flex align-center justify-between px-16 active-cursor"
      :class="[
        { active },
        filterBoolean(border, 'list-no-border'),
        filterBoolean(dragstate, 'active'),
      ]"
    >
      <div class="inline-flex align-center">
        <slot name="head">
          <x-icon
            :name="leftIcon"
            class="icon mr-2 event-none"
            size="14"
            :dark="active"
          >
          </x-icon>
          <span class="title">{{ title }}</span>
        </slot>
      </div>
      <div>
        <x-icon :name="rightIcon" :dark="active" size="14"></x-icon>
      </div>
    </div>
  </div>
</template>

<script lang="ts"></script>

<script setup lang="ts">
  import { filterBoolean } from '@/utils/utils';
  import { computed, ref } from 'vue';
  import './index.scss';

  // eslint-disable-next-line vue/no-export-in-script-setup

  /**
   * 描述:属性
   */
  const props = defineProps({
    data: [Array],
    leftIcon: {},
    rightIcon: String,
    width: {
      type: String,
      default: '100%',
    },
    dence: {
      type: Boolean,
      default: false,
    },
    title: {
      type: String,
    },
    block: {
      type: Boolean,
    },
    border: {
      type: Boolean,
      default: true,
    },
    active: {
      type: Boolean,
      default: false,
    },
    draggable: {
      type: Boolean,
      default: false,
    },
    dragstate: {
      type: Boolean,
      default: false,
    },
  });

  const emit = defineEmits(['update:active', 'onClick', 'onEnter']);
  const selectItem = () => {
    emit('update:active', !props.active);
    emit('onClick');
  };
  const style = computed(() => {
    return {
      width: props.width,
    };
  });

  const klass = computed(() => {
    return [filterBoolean(!props.block, 'block', 'inline-block')];
  });
</script>

<script lang="ts">
  export default {
    name: 'in-list',
  };
</script>
