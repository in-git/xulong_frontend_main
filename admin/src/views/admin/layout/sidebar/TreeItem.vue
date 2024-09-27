<template>
  <div>
    <a-sub-menu
      :title="getTitle(item)"
      :key="item.id"
      v-if="item.children && item.children?.length > 0 && !item.hidden"
    >
      <template #icon>
        <Icon :title="getTitle(item).slice(0, 1)"></Icon>
      </template>
      <template v-if="!item.hidden">
        <template v-for="m in item.children">
          <template v-if="!m.hidden">
            <template v-if="m.children && m.children.length > 0">
              <TreeItem :item="m"></TreeItem>
            </template>
            <a-menu-item v-else :key="m.id">
              <template #icon>
                <Icon :title="getTitle(m).slice(0, 1)"></Icon>
              </template>
              {{ getTitle(m) }}
            </a-menu-item>
          </template>
        </template>
      </template>
    </a-sub-menu>
    <a-menu-item v-else-if="!item.hidden" :key="`${item.id}`">
      <template #icon>
        <Icon :title="getTitle(item).slice(0, 1)"></Icon>
      </template>
      {{ getTitle(item) }}
    </a-menu-item>
  </div>
</template>

<script setup lang="ts">
import type { UserRouter } from '@/api/modules/user/user';
import Icon from './Icon.vue';

const { t } = useI18n();

defineProps<{ item: UserRouter }>();

const getTitle = (item: UserRouter) => {
  if (item.meta?.title) {
    return t(item.meta.title);
  }
  return item.meta?.title;
};
</script>

<style lang="scss" scoped>
.icon {
  background: var(--nav-background);
  border: 1px solid var(--border-color);
}
</style>
