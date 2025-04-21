<template>
  <div>
    <a-button type="text" shape="circle" v-if="modelValue" @click="modelValue = !modelValue">
      <MinusOutlined />
    </a-button>
    <a-button type="text" shape="circle" v-else @click="modelValue = !modelValue">
      <PlusOutlined />
    </a-button>
  </div>
</template>

<script setup lang="ts">
const modelValue = defineModel<boolean>('modelValue');
</script>

<style lang="scss" scoped></style>
