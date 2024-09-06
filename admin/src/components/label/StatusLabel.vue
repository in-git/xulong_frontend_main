<template>
  <div>
    {{ getLabel(statusOptions, status) }}
  </div>
</template>

<script setup lang="ts">
import { statusOptions } from '@/data/system.options';
import { getLabel } from '@/utils/common/utils';

defineProps<{
  status: string;
}>();
</script>

<style lang="scss" scoped></style>
