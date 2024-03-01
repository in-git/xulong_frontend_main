<template>
  <a-layout class="layout">
    <a-layout-sider v-model:collapsed="collapsed" :theme="page.$state.menuBackground">
      <div>
        <div v-if="collapsed" class="logo-title flex flex-s">ESL</div>
        <div v-else class="logo"></div>
      </div>
      <a-menu
        v-model:selectedKeys="parentMenuKey"
        :theme="page.$state.menuBackground"
        class="h-100"
        :items="parentMenu"
        @select="selectMenu"
      ></a-menu>
    </a-layout-sider>

    <a-layout style="min-height: 100vh">
      <a-layout-header style="background: #fff" class="px-0">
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
            <RouterView></RouterView>
          </div>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>
<script setup lang="ts">
import router from '@/router';
import { pageStore } from '@/store/page/utils';
import { useCloned } from '@vueuse/core';
import type { SelectInfo } from 'ant-design-vue/es/menu/src/interface';
import { ref } from 'vue';
import LayoutHeader from './header/LayoutHeader.vue';
import TabsVue from './tabs/Tabs.vue';

import {
  collapsed,
  convert,
  findMenu,
  getUserRouters,
  rawMenu,
  routerInfo,
  type Menu,
} from './layout';

const page = pageStore();
const uRouter = useRouter();

const parentMenu = ref<Menu[]>([]);
const parentMenuKey = ref<string[]>([]);
/*  */
const selectedKeys = ref<string[]>([]);
const menuList = ref<Menu[]>([]);

/* Goto the router */
const select = (data: SelectInfo) => {
  // const path = data.item.path.toLocaleLowerCase();
  console.log(data);

  const name = data.item.path.split('/').join('-');

  if (uRouter.hasRoute(name)) {
    router.push({
      name,
    });
  }
};

const selectMenu = (e: SelectInfo) => {
  routerInfo.value.title = e.item.title?.toString() || '';
  routerInfo.value.path = e.item.path || '';
  const subMenus = findMenu(rawMenu.value, e.key);
  if (subMenus) {
    menuList.value = convert(subMenus.children);
  }
};
/* Load all menus */
const loadMenus = async () => {
  const menuData = useCloned(rawMenu.value).cloned.value[0].children;
  menuList.value = convert(menuData);
  parentMenuKey.value = [rawMenu.value[0].id];
  parentMenu.value = rawMenu.value.map(e => {
    if (e.hidden) {
      return false;
    }
    if (e.meta) {
      return {
        key: e.id,
        icon: '',
        label: e.meta?.title,
        title: e.meta?.title,
        children: '',
        path: e.path,
      } as any;
    } else {
      const { meta, id, children, path } = e.children[0];
      return {
        key: id,
        icon: '',
        label: meta?.title,
        title: meta?.title,
        children,
        path: path,
      };
    }
  });
};
onMounted(async () => {
  if (rawMenu.value.length === 0) {
    await getUserRouters();
  }
  await loadMenus();
});
</script>
<style scoped lang="scss">
.logo {
  height: 64px;
  background: #adadad;
  color: white;
  border: 1px solid #eee;
}
.logo-title {
  @extend .logo;
  background: none;
}
.web-title {
  text-align: center;
  color: white;
  padding: 4px;
  font-size: 16px;
}
.page-title {
  height: 64px;
  text-align: center;
  color: white;
  font-size: 16px;
}
.layout {
  height: 100vh;
}
</style>
