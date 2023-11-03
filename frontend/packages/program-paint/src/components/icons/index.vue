<template>
  <div class="inline-flex icon-container flex-s" :class="outerKlass">
    <span class="components-icon align-center justify-center">
      <i :class="[`bi-${name}`, klass]" :style="style"></i>
    </span>
  </div>
</template>

<script setup lang="ts">
  import { filterBoolean } from '@/utils/utils';
  import { computed } from 'vue';

  /**
   * 注释:
   *    name:对应图标名字
   *
   * */
  const props = defineProps({
    name: String,
    size: String,
    color: String,
    dark: Boolean,
    light: Boolean,
    pointer: Boolean,
    primary: Boolean,
    hasBorder: Boolean,
    bg: {
      type: Boolean,
      default: false,
    },
    rotate: {
      default: '0DEG',
      type: [String, Number],
    },
    disabled: Boolean,
  });

  const style = computed(() => {
    return {
      fontSize: props.size,
      color: props.color,
      transform: `rotate(${props.rotate}deg)`,
    };
  });
  const outerKlass = computed(() => {
    return [
      filterBoolean(props.bg, 'has-bg'),
      filterBoolean(props.dark, 'dark'),
      filterBoolean(props.light, 'light'),
      filterBoolean(props.hasBorder, 'has-border'),
      filterBoolean(props.primary, 'color-primary'),
      filterBoolean(props.pointer, 'cursor-pointer'),
    ];
  });
  const klass = computed(() => {
    return [
      `rotate-${props.rotate}`,
      filterBoolean(props.disabled, 'icon-disabled'),
    ];
  });
</script>

<script lang="ts">
  export default {
    name: 'XIcon',
  };
</script>

<style lang="scss" scoped>
  .has-bg {
    border-radius: 2px;
    &:hover {
      background-color: #eeeeeee7;
    }
  }
  .icon-container {
    line-height: v-bind(size);
    width: v-bind(size);
    height: v-bind(size);
    .components-icon {
      display: inline-flex;
      width: 24px;
      background-color: transparent;
      height: 24px;
      .rotate-45 i::before {
        transform: rotate(45deg);
      }
    }
    .icon-disabled {
      pointer-events: none;
      opacity: 0.5;
    }
  }
  .dark {
    &:hover {
      color: white;
    }
  }
  .color-primary {
    i {
      color: $primary;
    }
  }
  .light {
    &:hover {
      color: black;
    }
  }
  .has-border {
    border: 1px solid #eee;
    border-radius: 2px;
  }
</style>
