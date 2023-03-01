<template>
  <div>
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
        :r="width / 2"
        :stroke="config.stroke"
        :stroke-width="config.strokeWidth"
      />
    </svg>
  </div>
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

<style lang="scss" scoped></style>
