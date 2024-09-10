<template>
  <div class="flex-1">
    <ThemeCanvas :data="data" edit :scale="scale"></ThemeCanvas>
  </div>
</template>

<script setup lang="ts">
import type { LcdTheme } from '@/api/modules/lcd/theme';
const scale = ref(1);

defineProps<{
  data: LcdTheme;
}>();
</script>

<style lang="scss" scoped></style>
