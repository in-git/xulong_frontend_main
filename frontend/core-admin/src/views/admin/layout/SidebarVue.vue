<template>
  <div>
    <div class="text-center p-8">
      <img
        v-if="!collapsed"
        fit="fill"
        :preview="false"
        :src="comLogo"
        class="w-100"
        height="80"
        @load="load"
      />
    </div>
    <a-menu v-model:open-keys="openKeys" :collapsed="collapsed" @menu-item-click="onClickMenuItem">
      <template v-for="item in menuList" :key="item.id">
        <template v-if="!item.meta">
          <div v-show="!item.hidden">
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
          :title="t[item.meta.title] || item.meta.title"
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
    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { getRouters } from "@/api/service/system/menu";
import translate from "@/hook/useTranslate";
import { routes } from "@/router";
import ArcoVueIcon from "@arco-design/web-vue/es/icon";
import { computed, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { collapsed, pageSetting } from "./bus";
import logo from "./logo";

function convertToCamelCase(input: string): string {
  return input
    .replace(/-([a-z])/g, (_, match) => match.toUpperCase())
    .replace(/^[a-z]/, (match) => match.toUpperCase());
}

interface Meta {
  title: string;
  icon: string;
  noCache: boolean;
}
interface Routers {
  id: string;
  path: string;
  hidden: boolean;
  component: string;
  children: Routers[];
  meta: Meta;
}

const openKeys = ref([]);
const t = translate("菜单");
const router = useRouter();
const loading = ref(false);

const comLogo = computed(() => {
  return pageSetting.value.logo || logo;
});
const load = () => {
  loading.value = false;
};
const useKeys = ref<string[]>([]);
const menuList = ref<Routers[]>([]);

onMounted(() => {
  getRouters().then((res) => {
    if (res.code === 200) {
      menuList.value = res.data;
    }
  });
});

const onClickMenuItem = async (item: string) => {
  // currentNavigation.value = item;
  routes[1].children?.forEach((e) => {
    if (e.name === item) {
      router.push({
        path: `/${item}/`
      });
    }
  });
};

watch(
  router.currentRoute,
  () => {
    useKeys.value = [];
    useKeys.value.push(router.currentRoute.value.name?.toString() || "");
  },
  {
    deep: true,
    immediate: true
  }
);
</script>

<style></style>
