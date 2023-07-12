<template>
  <div class="form-card px-24 pb-24">
    <div class="flex justify-between w-100 align-center text-bold">
      <div>{{ title }}</div>
      <div>
        <slot name="extra"></slot>
      </div>
    </div>
    <div class="card-content p-12 mt-12">
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
var props = defineProps<{
  title: string;
}>();
</script>

<style lang="scss" scoped>
.form-card {
  background-color: #f8f8f8;
  .card-content {
    background-color: white;
    border-radius: 8px;
  }
}
</style>
