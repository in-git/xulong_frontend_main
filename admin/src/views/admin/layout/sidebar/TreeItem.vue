<template>
  <div>
    <a-sub-menu
      :title="t(item.meta.title)"
      :key="item.id"
      v-if="item.children && item.children?.length > 0 && !item.hidden"
    >
      <template #icon>
        <Icon :title="t(item.meta.title).slice(0, 1)"></Icon>
      </template>
      <template v-if="!item.hidden">
        <template v-for="m in item.children">
          <template v-if="!m.hidden">
            <template v-if="m.children && m.children.length > 0">
              <TreeItem :item="m"></TreeItem>
            </template>
            <a-menu-item v-else :key="m.id">
              <template #icon>
                <Icon :title="t(m.meta?.title).slice(0, 1)"></Icon>
              </template>
              {{ t(m.meta.title) }}
            </a-menu-item>
          </template>
        </template>
      </template>
    </a-sub-menu>
    <a-menu-item v-else-if="!item.hidden" :key="`${item.id}`">
      <template #icon>
        <Icon :title="item.meta?.title.slice(0, 1)"></Icon>
      </template>
      {{ t(item.meta.title) }}
    </a-menu-item>
  </div>
</template>

<script setup lang="ts">
import type { UserRouter } from '@/api/modules/user/user';
import Icon from './Icon.vue';

const { t } = useI18n();

defineProps<{ item: UserRouter }>();
</script>

<style lang="scss" scoped>
.icon {
  background: var(--nav-background);
  border: 1px solid var(--border-color);
}
</style>
