<template>
  <div class="list-item">
    <slot></slot>
  </div>
</template>

<script setup lang="ts"></script>
<script lang="ts">
/**
 * todo:
 *
 * */
export default {
  name: "x-list-item",
};
</script>

<style lang="scss" scoped>
.list-item {
  height: 36px;
  line-height: 36px;
  font-size: 12px;
}
</style>
