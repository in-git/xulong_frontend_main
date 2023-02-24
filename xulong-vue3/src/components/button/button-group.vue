<template>
  <div class="x-button-group inline-flex">
    <div v-for="item,k in data" :key="k">{{ item.text }}</div>
  </div>
</template>

<script setup lang="ts">
var props = defineProps({
  data: Array as any,
});
</script>
<script  lang="ts">
export default {
  name: "x-button-group",
};
</script>

<style lang="scss" scoped>
</style>