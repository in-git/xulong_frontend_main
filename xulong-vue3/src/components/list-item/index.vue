<template>
  <div class="list-item flex-wrap align-center">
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
  line-height: 36px;
  font-size: 12px;
  flex-wrap: wrap;
  width: 100%;
}
</style>
