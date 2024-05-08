<template>
  <div class="page-setting w-100 h-100">
    <div class="settings flex h-100 w-100">
      <div class="sidebar">
        <a-menu class="h-100" v-model:selected-keys="selectedKeys">
          <a-menu-item :key="item.key" @click="selectNav(item)" v-for="(item, key) in nav">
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
import { BgColorsOutlined, SettingOutlined, TableOutlined } from '@ant-design/icons-vue';

import { nanoid } from 'nanoid';
import SystemVue from './system/System.vue';
import TableVue from './table/Table.vue';
import ThemeVue from './theme/Theme.vue';

const selectedKeys = ref(['appearance']);
const emit = defineEmits(['close']);

const nav: Nav[] = [
  {
    title: 'Appearance',
    icon: markRaw(BgColorsOutlined),
    id: nanoid(),
    component: markRaw(ThemeVue),
    key: 'appearance',
  },
  {
    title: 'System Setting',
    icon: markRaw(SettingOutlined),
    id: nanoid(),
    component: markRaw(SystemVue),
    key: 'system',
  },
  {
    title: 'Table Setting',
    icon: markRaw(TableOutlined),
    id: nanoid(),
    component: markRaw(TableVue),
    key: 'table',
  },
];

const current = ref<Nav>(nav[0]);

interface Nav {
  title: string;
  icon: any;
  id: string;
  component: any;
  key: string;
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
    .sidebar {
      width: 200px;
      background: #252525;
      color: white;
      line-height: 40px;
    }
  }
  .content {
    overflow-y: auto;
  }
}
</style>
