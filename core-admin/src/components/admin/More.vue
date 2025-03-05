<template>
  <div>
    <slot v-if="expand"></slot>
    <a-divider class="cursor-pointer" @click="expand = !expand">
      <div class="text-gray-500">
        <div v-if="!expand">更多<IconDoubleDown /></div>
        <div v-else>收起<IconDoubleUp /></div>
      </div>
    </a-divider>
  </div>
</template>

<script setup lang="ts">
const expand = defineModel<boolean>();
</script>

<style lang="scss" scoped></style>
