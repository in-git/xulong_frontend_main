<template>
  <div>
    <a-avatar shape="square" :size="32" class="icon">
      <span class="text-[12px] text-gray-500">{{ title }}</span>
    </a-avatar>
  </div>
</template>

<script setup lang="ts">
defineProps<{ title: string }>();
</script>

<style lang="scss" scoped>
.icon {
  background: var(--nav-background);
  border: 1px solid var(--border-color);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
</style>
