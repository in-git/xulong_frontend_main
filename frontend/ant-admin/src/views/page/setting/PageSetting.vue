<template>
  <div class="page-setting">
    <VueDraggable
      :w="800"
      :h="600"
      v-model:x="x"
      v-model:y="y"
      :resizable="false"
      drag-handle=".header"
      @dragstop="dragstop"
    >
      <div class="header flex justify-between align-center">
        <div>页面配置</div>
        <div>
          <Icon @click="close">
            <CloseOutlined />
          </Icon>
        </div>
      </div>
      <div class="settings flex h-100 w-100">
        <div class="sidebar p-4">
          <ul>
            <li
              v-for="(item, key) in nav"
              :key="key"
              :class="{ active: item.id === current.id }"
              @click="selectNav(item)"
              class="flex gc-4 align-center"
            >
              <div class="icon">
                <component :is="item.icon"></component>
              </div>
              {{ item.title }}
            </li>
          </ul>
        </div>
        <div class="content flex-1">
          <component :is="current.component"></component>
        </div>
      </div>
    </VueDraggable>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { BgColorsOutlined, CloseOutlined, SettingOutlined } from '@ant-design/icons-vue';
import VueDraggable from 'draggable-resizable-vue3';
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
const close = () => {
  emit('close');
};
const x = ref(window.innerWidth / 2 - 400);
const y = ref(window.innerHeight / 2 - 300);
const current = ref<Nav>(nav[0]);
const maxHeight = window.innerHeight;

interface Nav {
  title: string;
  icon: any;
  id: string;
  component: any;
}

const selectNav = (item: Nav) => {
  current.value = item;
};

const dragstop = () => {
  if (y.value < 0) {
    y.value = 0;
  }

  if (y.value > maxHeight - 100) {
    y.value = maxHeight - 100;
  }
};
</script>

<style lang="scss" scoped>
$hh: 42px;
.header {
  line-height: $hh;
  padding: 0 12px;
  cursor: move;
  background: #0d0d0e;
  color: white;
}
.drv {
  border: 1px solid #eee;
  box-shadow: 0 0 25px #a0a0a065;
  border-radius: 4px;
  overflow: hidden;
}
.page-setting {
  position: absolute;
  line-height: initial;
  top: 0;
  left: 0;
  .settings {
    height: calc(100% - $hh);
    column-gap: 8px;
    .sidebar {
      width: 200px;
      background: #252525;
      color: white;
      ul {
        li {
          line-height: $hh;
          padding: 0 12px;
          border-radius: var(--radius);
          cursor: pointer;
          user-select: none;
        }
        li.active {
          background: var(--primary);
        }
      }
      .icon {
        width: 32px;
        height: 32px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
  }
}
</style>
