<template>
  <a-layout class="layout">
    <a-layout-sider v-model:collapsed="collapsed" collapsible>
      <div>
        <div v-if="collapsed" class="logo-title flex flex-s">ESL</div>
        <div v-else class="logo"></div>
      </div>

      <a-menu
        v-model:selectedKeys="selectedKeys"
        theme="dark"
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
import { getRouters } from '@/api/modules/menu/menu';
import type { UserRouters } from '@/api/modules/menu/types';
// import * as Icons from '@ant-design/icons-vue';
import router from '@/router';
import { HomeFilled } from '@ant-design/icons-vue';
import type { SelectInfo } from 'ant-design-vue/es/menu/src/interface';
import { ref } from 'vue';
import LayoutHeader from './header/LayoutHeader.vue';
// console.log(Icons);

interface Menu {
  key: number | string;
  icon: any; // 这里需要根据具体情况设置图标
  label: string;
  title: string;
  children: Menu[];
}

const convert = (source: UserRouters[]): Menu[] => {
  return source.map(item => {
    const target: any = {
      key: item.id,
      icon: () => h(HomeFilled), // 这里需要根据具体情况设置图标
      label: '',
      title: '',
      path: item.path,
      _component: item.component,
    };
    if (item.hidden) {
      return null;
    }
    if (!item.meta) {
      target.title = item.children[0].meta?.title || '';
      target.label = item.children[0].meta?.title || '';
      target.path = item.children[0].path || '/';
    } else {
      target.title = item.meta?.title || '';
      target.label = item.meta?.title || '';
      if (item.children && item.children.length > 0 && target) {
        // @ts-ignore
        target.children = convert(item.children);
      }
    }
    return target;
  });
};
/*  */
const localComponents: any = import.meta.glob('../modules/**/*.vue');
const select = (data: SelectInfo) => {
  console.log('==', data.item);
  router.push({
    name: data.item.path,
  });
};
/*  */
const collapsed = ref(false);
const selectedKeys = ref(['1']);
const menuList = ref<Menu[]>([]);

/* Load all menus */
const loadMenus = async () => {
  const { data } = await getRouters();
  if (data.data) {
    menuList.value = convert(data.data);
  }
};
/* load /views/** /*.vue */
const loadFilesWithRouters = () => {
  Object.keys(localComponents).forEach(key => {
    //匹配.vue结尾的文件名
    const match: RegExpMatchArray | null = key.match(/[\w]+(?=.vue)/);
    if (!match) return;
    //组件名
    const name: string = match[0].toLocaleLowerCase();
    //组件实例
    console.log(name.toLocaleLowerCase());

    router.addRoute('layout', {
      name,
      path: name,
      component: () => import(`../modules/${name}/${name}.vue`),
    });
  });
};
onMounted(() => {
  loadMenus();
  loadFilesWithRouters();
});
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
