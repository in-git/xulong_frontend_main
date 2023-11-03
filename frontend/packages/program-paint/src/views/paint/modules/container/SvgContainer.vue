<template>
  <svg
    :viewBox="`0 0 ${width} ${height}`"
    :fill="child.fill"
    xmlns="http://www.w3.org/2000/svg"
  >
    <rect
      v-if="type === SvgEnumType.RECT"
      :width="width"
      :height="height"
      :stroke="stroke"
      :stroke-width="strokeWidth"
    />

    <circle
      v-if="type === SvgEnumType.CIRCLE"
      :cx="width / 2"
      :cy="height / 2"
      :r="Math.abs(width / 2 - child.r)"
      :stroke="stroke"
      :stroke-width="strokeWidth"
    />

    <g
      v-if="type === SvgEnumType.PATH"
      :transform="`scale(${width / child.w} ${height / child.h})`"
    >
      <path :d="child.d" :stroke="stroke" :stroke-width="strokeWidth" />
    </g>
  </svg>
</template>

<script setup lang="ts">
  import { SvgEnumType } from '@/types/SvgShape';

  const props = defineProps({
    type: String,
    stroke: String,
    strokeWidth: [Number, String],
    width: {
      type: Number,
      default: 0,
    },
    height: {
      type: Number,
      default: 0,
    },
    child: {
      type: Object as any,
    },
  });
</script>

<style lang="scss" scoped>
  svg {
    position: absolute;
    top: 0;
    left: 0;
    border: none;
  }
</style>
