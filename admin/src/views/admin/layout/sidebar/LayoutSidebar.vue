<template>
  <div class="h-[100vh] overflow-auto">
    <a-card
      class="sticky top-0 z-10"
      :body-style="{ padding: '1rem' }"
      v-if="!pageStore.$state.collapsed"
    >
      <template #cover>
        <XImage style="object-fit: contain" :height="84" :src="image" v-if="!!image" />
      </template>
      <div class="flex justify-between items-center">
        <span class="font-bold text-[1.5rem]">{{ t('菜单') }}</span>
        <span>
          <SyncOutlined @click="clearMenus" />
        </span>
      </div>
    </a-card>
    <a-menu
      v-model:selected-keys="selectedKeys"
      :open-keys="expandMenus"
      @select="onSelect"
      mode="inline"
    >
      <template v-for="item in userMenus" :key="item.id">
        <TreeItem :item="item" />
      </template>
    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { findUserRouter, userMenus, clearMenus } from '@/api/modules/user/utils';
import TreeItem from './TreeItem.vue';
import { gotoRouter } from '@/router/utils';
import { parentRouters, currentRouter } from '../data/router';
import { SyncOutlined } from '@ant-design/icons-vue';
import usePageStore from '@/store/pages';

const pageStore = usePageStore();
const selectedKeys = ref();

const { t } = useI18n();
defineProps<{
  image?: string | undefined;
}>();

const onSelect = (data: any) => {
  const target = findUserRouter(userMenus.value, data.key, 'id');
  if (target) {
    gotoRouter(target.path);
  }
};
const expandMenus = computed(() => {
  let keys = parentRouters.value.map(e => {
    return e.id;
  });
  return keys;
});

watch(
  currentRouter,
  () => {
    const target = findUserRouter(userMenus.value, currentRouter.value, 'path');
    if (target) {
      selectedKeys.value = [target.id];
    }
  },
  {
    immediate: true,
  },
);
</script>

<style lang="scss" scoped></style>
