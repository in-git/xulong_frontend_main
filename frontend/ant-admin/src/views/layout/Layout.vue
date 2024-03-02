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
          <div class="sub-menus">
            <template v-if="menuList.length > 0">
              <a-menu
                v-model:selectedKeys="selectedKeys"
                mode="inline"
                :items="menuList"
                @select="select"
                class="w-100"
              ></a-menu>
            </template>

            <a-empty v-else class="mt-24">
              <span class="text-999 text-12">Please select the parent router</span>
            </a-empty>
          </div>

          <div class="flex-1">
            <TabsVue></TabsVue>
            <div style="height: calc(100% - 48px); overflow-y: auto">
              <RouterView v-slot="{ Component }">
                <transition name="slide-fade">
                  <KeepAlive>
                    <component :is="Component"></component>
                  </KeepAlive>
                </transition>
              </RouterView>
            </div>
          </div>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>
<script setup lang="ts">
import logoPng from '@/assets/logo.png';
import { clearWin } from '@/data/config/window';
import router from '@/router';
import { pageStore } from '@/store/page/utils';
import type { SelectInfo } from 'ant-design-vue/es/menu/src/interface';
import { ref } from 'vue';
import LayoutHeader from './header/LayoutHeader.vue';
import { convert, findMenu, getUserRouters, rawMenu, routerInfo, type Menu } from './layout';
import TabsVue from './tabs/Tabs.vue';
import { createRouterHistory } from './tabs/tabs';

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

  if (subMenus) {
    menuList.value = convert(subMenus?.children || []);
  }
};
const selectMenu = (e: SelectInfo) => {
  const routerName = `${e.key}`;
  if (e.key)
    if (uRouter.hasRoute(routerName)) {
      const { path, label } = e.item.originItemValue as any;
      createRouterHistory({
        title: label || 'Untitled',
        path: path,
        name: path,
        closeable: true,
      });
    } else {
      setChildrenMenu({
        path: e.item.path,
        title: e.item.title as string,
        key: `${e.key}`,
      });
    }
};

/* Load all menus */
const loadMenus = async () => {
  parentMenu.value = rawMenu.value.map(e => {
    if (e.hidden) {
      return false;
    }

    let menuItem: any = {};
    if (!e.meta) {
      const { meta, children, path } = e.children[0];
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
});

watch(
  uRouter.currentRoute,
  v => {
    parentMenuKey.value = [`${v.name?.toString()}`];
    clearWin();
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
.sub-menus {
  width: 160px;
  border-right: 1px solid #ddd;
  .empty-menu {
    color: orange;
    text-align: center;
  }
}
</style>
