<template>
  <div>
    <span v-if="text">
      {{ text }}
    </span>
    <span class="text-gray-400" v-else>没有数据</span>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  text?: string | number;
}>();
</script>

<style lang="scss" scoped></style>
