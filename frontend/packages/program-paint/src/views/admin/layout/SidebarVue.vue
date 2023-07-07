<template>
  <div>
    <div class="text-center">
      <a-spin :loading="loading">
        <img
          @load="load"
          fit="fill"
          :preview="false"
          :src="logURL"
          class="w-100"
          height="80"
        />
      </a-spin>
    </div>
    <a-menu :selected-keys="useKeys">
      <div v-for="item in menuList">
        <a-sub-menu
          :title="t[item.meta.title]"
          :key="item.meta.path"
          v-if="item.name"
          v-show="!item.hidden"
        >
          <template #icon>
            <component :is="getIcon(item.meta.icon)"></component>
          </template>
          <a-menu-item
            :key="m.component"
            @click="onClickMenuItem(m)"
            v-for="m in item.children"
            v-show="!m.hidden"
          >
            <template #icon>
              <component :is="getIcon(m.meta.icon)"></component>
            </template>
            {{ t[m.meta.title] }}
          </a-menu-item>
        </a-sub-menu>
        <a-menu-item
          v-if="!item.name"
          :key="getPath(item)"
          @click="onClickMenuItem(item.children[0])"
          v-show="!item.hidden"
        >
          <template #icon>
            <component :is="getIcon(item.children[0].meta.icon)"></component>
          </template>
          {{ t[item.children[0].meta.title] }}
        </a-menu-item>
      </div>
    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { frontend, host } from "@/api/config/http";
import { getRouters } from "@/api/service/system/menu";
import { navItem } from "@/api/service/system/types";
import { currentNavigation } from "@/data/bus/system";
import translate from "@/hook/useTranslate";
import { onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import iconMap from "./icons";

const t = translate("菜单");
const router = useRouter();
const loading = ref(false);
const logURL = frontend + "/src/assets/image/logo.png";

const load = () => {
  loading.value = false;
};
const useKeys = ref<string[]>([]);
const menuList = ref([] as Array<any>);

onMounted(() => {
  getRouters().then((res) => {
    if (res.code === 200) {
      menuList.value = res.data;
    }
  });
});

const onClickMenuItem = async (item: navItem) => {
  currentNavigation.value = item;
  router.push({
    path: "/home/",
    query: {
      module: item.component,
    },
  });
};

const getPath = (item: any) => {
  return item.children[0].component;
};
const getIcon = (icon: string) => {
  return iconMap[icon];
};
watch(
  router.currentRoute,
  () => {
    useKeys.value = [];
    const componentName: any = router.currentRoute.value.query.module;
    if (!componentName) return;
    useKeys.value.push(componentName);
  },
  {
    deep: true,
    immediate: true,
  }
);
</script>
