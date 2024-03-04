<template>
  <a-layout class="layout">
    <a-layout-sider :collapsed="true" :theme="page.$state.menuBackground">
      <div class="logo">
        <img :src="logoPng" class="w-100 h-100" />
      </div>
      <a-menu
        v-model:selectedKeys="authStore.$state.currentMenu"
        :theme="page.$state.menuBackground"
        :items="parentMenu"
        @select="selectMenu"
      ></a-menu>
      <!-- <ul>
        <li v-for="item in parentMenu" :key="item.key" @select="selectMenu(item)">
          {{ item.label }}
        </li>
      </ul> -->
    </a-layout-sider>

    <a-layout style="min-height: 100vh">
      <a-layout-header hasSider style="background: #fff" class="px-0">
        <LayoutHeader></LayoutHeader>
      </a-layout-header>

      <a-layout-content>
        <div class="flex gc-4 h-100">
          <div class="sub-menus px-4">
            <template v-if="menuList.length > 0">
              <div class="my-12 text-12 text-999 text-bold">
                <AppstoreOutlined />
                Sub menus
              </div>
              <a-menu
                v-model:selectedKeys="selectedKeys"
                mode="inline"
                :items="menuList"
                @select="select"
                class="w-100"
              ></a-menu>
            </template>

            <a-empty v-else class="mt-24" description="Please select the parent router"></a-empty>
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
import type { UserRouters } from '@/api/modules/auth/menu/types';
import logoPng from '@/assets/logo.png';
import { getIcon } from '@/data/config/system';
import { clearWin } from '@/data/config/window';
import router from '@/router';
import { useAuthStore } from '@/store/auth/auth';
import { pageStore } from '@/store/page/utils';
import { AppstoreOutlined } from '@ant-design/icons-vue';
import type { SelectInfo } from 'ant-design-vue/es/menu/src/interface';
import { ref } from 'vue';
import LayoutHeader from './header/LayoutHeader.vue';
import { convert, findMenu, getUserRouters, rawMenu, routerInfo, type Menu } from './layout';
import TabsVue from './tabs/Tabs.vue';
import { createRouterHistory, routerHistory } from './tabs/tabs';

interface RouterMeta {
  path: string;
  title: string;
  icon?: any;
  key: string;
}
const authStore = useAuthStore();
const page = pageStore();

const parentMenu = ref<Menu[]>([]);
const selectedKeys = ref<string[]>([]);
const menuList = ref<Menu[]>([]);

/* Goto the router */
const select = (data: SelectInfo) => {
  const name = data.key.toString();
  const { title } = data.item;

  if (router.hasRoute(name)) {
    router.push({
      name,
    });
    createRouterHistory({
      title: `${title}` || 'Untitled',
      path: name,
      name,
      closeable: true,
    });
  }
};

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
  const { path, label, key, subs } = e.item.originItemValue as any;
  if (e.key)
    if (router.hasRoute(routerName)) {
      createRouterHistory({
        title: label || 'Untitled',
        path: path,
        name: path,
        closeable: true,
      });
    }

  if (subs) {
    menuList.value = convert(subs);
  } else {
    setChildrenMenu({
      path: e.item.path,
      title: label,
      key,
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
      menuItem = {
        label: meta?.title,
        path,
        key: path,
        children,
      };
    } else {
      const target = getIcon(e.meta.icon);
      let icon = undefined;
      if (target) {
        icon = h(getIcon(e.meta.icon));
      }

      menuItem = {
        label: e.meta?.title,
        path: e.path,
        key: e.id,
        subs: e.children,
        icon,
      };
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
let target: any = undefined;
const findSubMenus = (tree: UserRouters[], component: string) => {
  tree.forEach(e => {
    if (e.children && e.children.length > 0) {
      findSubMenus(e.children, component);
    } else if (e.component === component) {
      target = tree;
    }
  });
};
watch(
  router.currentRoute,
  v => {
    clearWin();
    selectedKeys.value = [`${v.name?.toString()}`];
    const component = v.path.replace('/layout/', '');
    findSubMenus(authStore.$state.menus, component);
    if (target) {
      menuList.value = convert(target);
    } else {
      return;
    }

    if (routerHistory.value.length === 1 && v.name) {
      createRouterHistory({
        title: `${v.meta?.title}` || '',
        path: v.path,
        name: `${v.name?.toString()}`,
        closeable: true,
      });
    }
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
