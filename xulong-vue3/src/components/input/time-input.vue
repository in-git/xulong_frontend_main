<template>
  <div class="x-time-input flex justify-between">
    <div class="text-999 text-12">选择时间</div>
    <div>
      <input type="time" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { nanoid } from "nanoid";

const id = nanoid();
</script>
<script lang="ts">
export default {
  name: "x-time-input",
};
</script>

<style lang="scss" scoped>
.x-time-input {
  width: 100%;
  border: 1px solid transparent;
  input {
    padding: 0;
    margin: 0;
    border: 1px solid transparent;
    background: none;
    width: 100px;
    height: 100%;
    padding: 0 8px;
    &:hover {
      border: 1px solid #eee;
    }
  }
}
</style>
