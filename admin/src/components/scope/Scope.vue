<template>
  <a-radio-group v-bind="$attrs" v-on="$emit" v-model:value="scope" :options="scopeOptions" />
</template>

<script setup lang="ts">
import { scopeOptions } from '@/data/system.options';
const scope = defineModel('modelValue');
</script>

<style lang="scss" scoped></style>
