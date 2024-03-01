<template>
  <a-layout class="layout">
    <a-layout-sider v-model:collapsed="collapsed" collapsible :theme="page.$state.menuBackground">
      <div>
        <div v-if="collapsed" class="logo-title flex flex-s">ESL</div>
        <div v-else class="logo"></div>
      </div>

      <a-menu
        v-model:selectedKeys="selectedKeys"
        :theme="page.$state.menuBackground"
        mode="inline"
        :items="menuList"
        @select="select"
      ></a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header style="background: #fff" class="px-12">
        <LayoutHeader></LayoutHeader>
      </a-layout-header>
      <a-layout-content style="margin: 0 16px">
        <RouterView></RouterView>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>
<script setup lang="ts">
import { getRouters } from '@/api/modules/ink-screen/menu/menu';
import type { UserRouters } from '@/api/modules/menu/types';
// import * as Icons from '@ant-design/icons-vue';
import router from '@/router';
import { pageStore } from '@/store/page/utils';
import { HomeFilled } from '@ant-design/icons-vue';
import type { SelectInfo } from 'ant-design-vue/es/menu/src/interface';
import { ref } from 'vue';
import LayoutHeader from './header/LayoutHeader.vue';
import { collapsed } from './layout';
// console.log(Icons);

interface Menu {
  key: number | string;
  icon: any;
  label: string;
  title: string;
  children: Menu[];
  path?: string;
}
const page = pageStore();
const uRouter = useRouter();
const route = useRoute();
const convert = (source: UserRouters[]): Menu[] => {
  return source.map(item => {
    const target: any = {
      icon: () => h(HomeFilled),
      label: '',
      title: '',
      path: item.path,
      _component: item.component,
    };
    if (item.hidden) {
      return null;
    }

    if (!item.meta) {
      const title = item.children[0].meta?.title.toLocaleLowerCase() || '';
      const path = item.children[0].path.toLocaleLowerCase() || '/';
      target.title = title;
      target.label = title;
      target.key = path;
      target.path = path;
    } else {
      const title = item.meta?.title.toLocaleLowerCase() || '';
      target.title = title;
      target.label = title;
      target.key = item.name?.toLocaleLowerCase();
      if (item.children && item.children.length > 0 && target) {
        // @ts-ignore
        target.children = convert(item.children);
      }
    }
    return target;
  });
};

/* Goto the router */
const select = (data: SelectInfo) => {
  const path = data.item.path.toLocaleLowerCase();
  console.log(path);

  if (uRouter.hasRoute(path)) {
    router.push({
      name: path,
    });
  }
};
/*  */
const selectedKeys = ref<string[]>([]);
const menuList = ref<Menu[]>([]);

/* Load all menus */
const loadMenus = async () => {
  const { data } = await getRouters();
  if (data.data) {
    menuList.value = convert(data.data);
  }
};

onMounted(async () => {
  await loadMenus();
  const { path } = menuList.value[0];

  if (route.path === '/layout') {
    uRouter.push(`/layout/${path}`);
  }
});

watch(
  uRouter.currentRoute,
  v => {
    const index = v.path.split('/')[2] || '/';
    selectedKeys.value = [`${index}`];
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
  margin: 16px;
  background: #ffffff4d;
  border-radius: 4px;
  color: white;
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
