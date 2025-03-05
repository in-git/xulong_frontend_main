<template>
  <img :src="src + `?id=${id}`" alt="" />
</template>

<script setup lang="ts">
const id = nanoid();
defineProps<{
  src: string;
}>();
</script>

<style lang="scss" scoped></style>
