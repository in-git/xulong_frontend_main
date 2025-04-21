<template>
  <div>
    <a-tag v-for="(item, key) in data.filter((e) => !!e)" v-show="!!item" :key="key">
      {{ item }}
    </a-tag>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  data: any[];
}>();
</script>

<style lang="scss" scoped></style>
