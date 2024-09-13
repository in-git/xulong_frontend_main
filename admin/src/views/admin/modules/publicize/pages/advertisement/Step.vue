<template>
  <a-card class="mb-4">
    <a-steps :current="currentStep" :items="stepItems"></a-steps>
  </a-card>
</template>

<script setup lang="ts">
import { stepItems, currentStep } from './data';
</script>

<style lang="scss" scoped></style>
