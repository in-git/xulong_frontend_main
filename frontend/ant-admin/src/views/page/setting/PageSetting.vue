<template>
  <div class="page-setting w-100 h-100">
    <div class="settings flex h-100 w-100">
      <div class="sidebar">
        <a-menu class="h-100">
          <a-menu-item @click="selectNav(item)" v-for="(item, key) in nav" :key="key">
            <template #icon>
              <component :is="item.icon"></component>
            </template>
            {{ item.title }}
          </a-menu-item>
        </a-menu>
      </div>
      <div class="content flex-1">
        <component :is="current.component"></component>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { BgColorsOutlined, SettingOutlined } from '@ant-design/icons-vue';

import { nanoid } from 'nanoid';
import SystemVue from './system/System.vue';
import ThemeVue from './theme/Theme.vue';

const emit = defineEmits(['close']);
const nav: Nav[] = [
  {
    title: '外观设置',
    icon: markRaw(BgColorsOutlined),
    id: nanoid(),
    component: markRaw(ThemeVue),
  },
  {
    title: '系统设置',
    icon: markRaw(SettingOutlined),
    id: nanoid(),
    component: markRaw(SystemVue),
  },
];

const current = ref<Nav>(nav[0]);

interface Nav {
  title: string;
  icon: any;
  id: string;
  component: any;
}

const selectNav = (item: Nav) => {
  current.value = item;
};
</script>

<style lang="scss" scoped>
$hh: 42px;
.page-setting {
  .settings {
    height: 100%;
    column-gap: 8px;
    .sidebar {
      width: 200px;
      background: #252525;
      color: white;
      line-height: 40px;
    }
  }
}
</style>
