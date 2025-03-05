<template>
  <div class="h-full">
    <a-menu
      v-model:open-keys="expandKeys"
      v-model:selected-keys="selectedMenus"
      @menu-item-click="onClickMenuItem"
      class="h-full"
    >
      <template v-for="item in menuList">
        <template v-if="!item.meta">
          <div v-show="!item.hidden" :key="item.id">
            <a-menu-item :key="`${item.children[0].path}`">
              <template #icon>
                <component
                  :is="(ArcoVueIcon as any)[convertToCamelCase(item.children[0].meta.icon)]"
                ></component>
              </template>
              {{ t[item.children[0].meta.title] || item.children[0].meta.title }}
            </a-menu-item>
          </div>
        </template>

        <a-sub-menu
          v-else-if="!item.hidden"
          :key="item.id"
          :title="t[item.meta?.title] || item.meta.title"
        >
          <template #icon>
            <component :is="(ArcoVueIcon as any)[convertToCamelCase(item.meta.icon)]"></component>
          </template>
          <a-menu-item v-for="v in item.children" v-show="!v.hidden" :key="`${v.component}`">
            <template #icon>
              <component :is="(ArcoVueIcon as any)[convertToCamelCase(v.meta.icon)]"></component>
            </template>
            {{ t[v.meta.title] || v.meta.title }}
          </a-menu-item>
        </a-sub-menu>
      </template>
      <a-menu-item v-if="userInfo.$state.user.platform === 'YI_JIE_TONG'">
        <template #icon>
          <icon-link />
        </template>
        <a href="https://pricetag.ejtjq.com/#/ad/image">LCD管理</a>
      </a-menu-item>
    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { getRouters } from "@/api/service/system/menu";

import { routes } from "@/router";
import { userStore } from "@/store/modules/user/user";
import { getToken, setToken } from "@/store/modules/user/utils";
import { openLink } from "@/utils/utils";
import ArcoVueIcon from "@arco-design/web-vue/es/icon";
import { useCloned } from "@vueuse/core";
import { useRoute, useRouter } from "vue-router";
import { currentRouter } from "../data";
import { breadcrumbItems, findRouterByPath, type Routers } from "./data";
import { systemStore } from "@/store/modules/system/system";
import { findParentNodes } from "@/utils/tree";
const expandKeys = ref<string[]>([]);

const store = systemStore();
const selectedMenus = ref<string[]>([]);
function convertToCamelCase(input: string): string {
  return input
    .replace(/-([a-z])/g, (_, match) => match.toUpperCase())
    .replace(/^[a-z]/, (match) => match.toUpperCase());
}
const userInfo = userStore();
const route = useRoute();
const t = translate("菜单");
const router = useRouter();

const menuList = ref<Routers[]>([]);

const findInfo = (data: any[], path: string) => {
  data.forEach((e) => {
    if (e.path === path) {
      const isExist = store.$state.routerList.find((v: any) => {
        if (v.key === `/${e.path}/`) {
          return v;
        }
        return null;
      });
      const item = {
        key: `/${e.path}/`,
        title: e.meta?.title
      };

      if (!isExist) {
        store.$state.routerList.push(item);
      }

      currentRouter.value = useCloned(item).cloned.value;
      return;
    }
    if (e.children && e.children.length > 0) {
      findInfo(e.children, path);
    }
  });
};

const onClickMenuItem = async (item: string) => {
  if (item.includes("http")) {
    openLink(item);
    return;
  }
  expandKeys.value.push(item);
  router.push({
    path: `/${item}/`
  });
  routes.forEach((e) => {
    if (e.name === item) {
      breadcrumbItems.value = findRouterByPath(item, menuList.value) || [];
    }
  });

  findInfo(menuList.value, item);
};
watch(
  route,
  async () => {
    const localToken = getToken();
    const { token } = route.query;
    if (token) {
      setToken(token as any);
      router.push({
        name: "home"
      });
    }
    if (localToken && menuList.value.length === 0) {
      const data = await getRouters();
      menuList.value = data.data;
    }

    const path = route.path as any;
    const currentPath = path.replaceAll("/", "");
    selectedMenus.value = [currentPath];
    breadcrumbItems.value = findRouterByPath(currentPath, menuList.value) || [];
    findInfo(menuList.value, currentPath);
  },
  {
    deep: true,
    immediate: true
  }
);
</script>

<style scoped lang="scss">
:deep(.arco-menu) {
  height: 100%;
}
</style>
