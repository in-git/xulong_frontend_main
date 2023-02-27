<template>
  <div class="x-date flex justify-between">
    <div class="text-999 text-12">选择日期</div>
    <input type="date" />
  </div>
</template>

<script setup lang="ts"></script>
<script lang="ts">
export default {
  name: "x-date-input",
};
</script>

<style lang="scss" scoped>
.x-date {
  width: 100%;
  border: 1px solid transparent;
  input {
    width: 100px;
    border: 1px solid transparent;
    &:hover {
      border: 1px solid #eee;
    }
  }
}
</style>
