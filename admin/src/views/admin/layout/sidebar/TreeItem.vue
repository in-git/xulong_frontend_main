<template>
  <div>
    <a-sub-menu
      :title="item.meta?.title"
      :key="item.id"
      v-if="item.children && item.children?.length > 0 && !item.hidden"
    >
      <template v-if="!item.hidden">
        <template v-for="m in item.children">
          <template v-if="!m.hidden">
            <template v-if="m.children && m.children.length > 0">
              <TreeItem :item="m"></TreeItem>
            </template>
            <a-menu-item v-else :key="m.id">
              {{ m.meta?.title }}
            </a-menu-item>
          </template>
        </template>
      </template>
    </a-sub-menu>
    <a-menu-item v-else-if="!item.hidden" :key="`${item.id}`">{{ item.meta?.title }}</a-menu-item>
  </div>
</template>

<script setup lang="ts">
import type { UserRouter } from '@/api/modules/user/user';

defineProps<{ item: UserRouter }>();
</script>

<style lang="scss" scoped></style>
