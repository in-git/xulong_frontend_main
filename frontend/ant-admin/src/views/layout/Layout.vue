<template>
  <a-layout class="layout">
    <a-layout-sider :collapsed="true" :theme="page.$state.menuBackground">
      <div class="logo">
        <img :src="logoPng" class="w-100 h-100" />
      </div>
      <a-menu
        v-model:selectedKeys="parentMenuKey"
        :theme="page.$state.menuBackground"
        :items="parentMenu"
        @select="selectMenu"
      ></a-menu>
    </a-layout-sider>

    <a-layout style="min-height: 100vh">
      <a-layout-header hasSider style="background: #fff" class="px-0">
        <LayoutHeader></LayoutHeader>
      </a-layout-header>

      <a-layout-content>
        <div class="flex gc-4 h-100">
          <a-menu
            v-model:selectedKeys="selectedKeys"
            mode="inline"
            :items="menuList"
            @select="select"
            style="width: 160px"
          ></a-menu>
          <div class="flex-1">
            <TabsVue></TabsVue>
            <div style="height: calc(100% - 48px); overflow-y: auto">
              <RouterView></RouterView>
            </div>
          </div>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>
<script setup lang="ts">
import logoPng from '@/assets/logo.png';
import router from '@/router';
import { pageStore } from '@/store/page/utils';
import { useCloned } from '@vueuse/core';
import type { SelectInfo } from 'ant-design-vue/es/menu/src/interface';
import { ref } from 'vue';
import LayoutHeader from './header/LayoutHeader.vue';
import { convert, findMenu, getUserRouters, rawMenu, routerInfo, type Menu } from './layout';
import TabsVue from './tabs/Tabs.vue';

const page = pageStore();
const uRouter = useRouter();

const parentMenu = ref<Menu[]>([]);
const parentMenuKey = ref<string[]>([]);
/*  */
const selectedKeys = ref<string[]>([]);
const menuList = ref<Menu[]>([]);

/* Goto the router */
const select = (data: SelectInfo) => {
  const name = data.item.path.split('/').join('-');
  if (uRouter.hasRoute(name)) {
    router.push({
      name,
    });
  }
};
interface RouterMeta {
  path: string;
  title: string;
  icon?: any;
  key: string;
}
const setChildrenMenu = (routerMeta: RouterMeta) => {
  routerInfo.value.title = routerMeta.title;
  routerInfo.value.path = routerMeta.path;

  const subMenus = findMenu(rawMenu.value, routerMeta.key);
  console.log(subMenus, routerMeta.key);

  if (subMenus) {
    menuList.value = convert(subMenus.children);
  }
};
const selectMenu = (e: SelectInfo) => {
  setChildrenMenu({
    path: e.item.path,
    title: e.item.title as string,
    key: `${e.key}`,
  });
};

/* Load all menus */
const loadMenus = async () => {
  const menuData = useCloned(rawMenu.value).cloned.value[0].children;
  menuList.value = convert(menuData);

  parentMenu.value = rawMenu.value.map(e => {
    if (e.hidden) {
      return false;
    }

    let menuItem: any = {};
    if (!e.meta) {
      const { meta, children, path, name } = e.children[0];
      menuItem.label = meta?.title;
      menuItem.path = path;
      menuItem.key = path;
      // menuItem.icon = meta?.icon;
      menuItem.children = children;
    }
    return menuItem;
  });
};

onMounted(async () => {
  if (rawMenu.value.length === 0) {
    await getUserRouters();
  }
  await loadMenus();

  uRouter.push({
    name: rawMenu.value[0].children[0].path,
  });
});

watch(
  uRouter.currentRoute,
  v => {
    parentMenuKey.value = [`${v.name?.toString()}`];
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>
<style scoped lang="scss">
.logo {
  height: 64px;
  border: 1px solid #eee;
}

.layout {
  height: 100vh;
}
</style>
