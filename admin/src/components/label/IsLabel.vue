<template>
  <div>
    {{ getLabel(isOptions, is) }}
  </div>
</template>

<script setup lang="ts">
import { isOptions, statusOptions } from '@/data/system.options';
import { getLabel } from '@/utils/common/utils';

defineProps<{
  is: string;
}>();
</script>

<style lang="scss" scoped></style>
