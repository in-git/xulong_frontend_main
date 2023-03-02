<template>
  <svg
    :viewBox="`0 0 ${width} ${height}`"
    :fill="config.fill"
    xmlns="http://www.w3.org/2000/svg"
  >
    <rect
      v-if="type === SvgEnumType.RECT"
      :x="config.x"
      :y="config.y"
      :width="width"
      :height="height"
      :stroke="config.stroke"
      :stroke-width="config.strokeWidth"
    />

    <circle
      v-if="type === SvgEnumType.CIRCLE"
      :cx="width / 2"
      :cy="height / 2"
      :r="Math.abs(width / 2 - config.strokeWidth)"
      :stroke="config.stroke"
      :stroke-width="config.strokeWidth"
    />

    <g :transform="`scale(${width / config.w} ${height / config.h})`">
      <path
        v-if="type === SvgEnumType.PATH"
        :d="config.d"
        :stroke="config.stroke"
        :stroke-width="config.strokeWidth"
      />
    </g>
  </svg>
</template>

<script setup lang="ts">
import { SvgEnumType } from "@/store/static/svg.config";

var props = defineProps({
  type: String,
  width: {
    type: Number,
    default: 0,
  },
  height: {
    type: Number,
    default: 0,
  },
  config: {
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
