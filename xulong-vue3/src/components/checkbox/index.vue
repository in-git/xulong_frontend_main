<template>
  <div class="x-checkbox">
    <label :for="id"> 标题 </label>
    <input type="checkbox" :id="id" />
  </div>
</template>

<script setup lang="ts">
import { nanoid } from "nanoid";

const id = nanoid();
</script>
<script lang="ts">
export default {
  name: "x-checkbox",
};
</script>

<style lang="scss" scoped>
.x-checkbox {
  display: inline-block;
}
</style>
