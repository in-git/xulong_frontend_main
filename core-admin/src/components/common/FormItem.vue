<template>
  <div class="form-item">
    <slot></slot>
  </div>
</template>

<script setup></script>

<style lang="scss" scoped>
.form-item {
  @apply flex gap-4 items-center mb-4;
  .label {
    width: 200px;
  }
}
</style>
