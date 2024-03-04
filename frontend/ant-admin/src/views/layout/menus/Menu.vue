<template>
  <ul class="menus">
    <li
      v-for="(item, key) in menus"
      :key="key"
      :class="{ active: store.$state.currentMenu.includes(`${item.key}`) }"
      @click="selectMenu(item)"
    >
      <div class="flex gc-8 justify-center align-center">
        <component class="text-16" :is="item.icon"></component>
        <span>{{ item.label }}</span>
      </div>
    </li>
  </ul>
</template>

<script setup lang="ts">
import router from '@/router';
import { useAuthStore } from '@/store/auth/auth';
import {
  convert,
  findMenu,
  menuList,
  rawMenu,
  routerInfo,
  type Menu,
  type RouterMeta,
} from '../layout';
import { createRouterHistory } from '../tabs/tabs';

const store = useAuthStore();

defineProps<{
  menus: Menu[];
}>();
const setChildrenMenu = (routerMeta: RouterMeta) => {
  routerInfo.value.title = routerMeta.title;
  routerInfo.value.path = routerMeta.path;

  const subMenus = findMenu(rawMenu.value, routerMeta.key);

  if (subMenus) {
    menuList.value = convert(subMenus?.children || []);
  }
};
const selectMenu = (e: Menu) => {
  const key = `${e.key}`;
  const { path, title, label } = e;
  store.$state.currentMenu = [key];
  if (e.key)
    if (router.hasRoute(key)) {
      createRouterHistory({
        title: label || 'Untitled',
        path: path || '',
        name: title,
        closeable: true,
      });
    }

  if (e.children) {
    menuList.value = convert(e.children as any);
  } else {
    setChildrenMenu({
      path: e.path || '',
      title: label,
      key,
    });
  }
};
</script>

<style lang="scss" scoped>
.menus {
  background-blend-mode: difference;
  li {
    padding: 12px 0;
    color: var(--ant-color-text);
    text-align: center;
    cursor: pointer;
  }
  li.active {
    background-color: var(--primary);
    color: white;
  }
}
</style>
