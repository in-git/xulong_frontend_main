<template>
  <div class="list-horizontal flex" :class="[`gc-${gc}`, `gr-${gr}`]">
    <div class="text-999 left-title text-12" :style="{ color: titleColor }">
      {{ title }}
    </div>
    <div class="action-list flex-1 w-100">
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * todo:
 *
 * */
const props = defineProps({
  title: String,
  gc: Number,
  gr: Number,
  titleColor: String,
});
</script>

<style lang="scss" scoped>
.list-horizontal {
  .left-title {
    width: 80px;
    line-height: $item-height;
  }
}
</style>
