<template>
  <XModal v-model="visible">
    <iframe :src="src" class="w-full h-full"></iframe>
  </XModal>
</template>

<script setup lang="ts">
const visible = defineModel<boolean>();
defineProps<{ src: string }>();
</script>

<style lang="scss" scoped></style>
