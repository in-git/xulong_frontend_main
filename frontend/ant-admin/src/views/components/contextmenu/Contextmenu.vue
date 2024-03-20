<template>
  <a-menu>
    <a-menu-item
      v-for="(item, key) in menuList"
      :key="key"
      @click="item.action(record)"
      :style="{ color: !item.danger ? '' : 'red' }"
    >
      {{ item.title }}
      <template #icon>
        <component :is="item.icon"></component>
      </template>
    </a-menu-item>
  </a-menu>
</template>

<script setup lang="ts">
interface ContextmenuData {
  title: string;
  icon: any;
  action: any;
  danger?: boolean;
}
defineProps<{
  menuList: ContextmenuData[];
  record: any;
}>();
</script>

<style lang="scss" scoped></style>
