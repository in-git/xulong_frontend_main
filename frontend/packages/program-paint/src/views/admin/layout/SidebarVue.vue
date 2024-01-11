<template>
  <div>
    <div class="text-center p-8">
      <img fit="fill" :preview="false" :src="comLogo" class="w-100" height="80" @load="load" />
    </div>
    <a-menu v-model:open-keys="openKeys" @menu-item-click="onClickMenuItem">
      <template v-for="item in menuList" :key="item.id">
        <a-menu-item
          v-if="item.children.length === 1"
          :key="`${item.component}`"
          :title="item.children[0].meta.title"
        >
          {{ item.children[0].meta.title }}
        </a-menu-item>

        <a-sub-menu v-else :key="item.component" :title="item.meta.title">
          <a-menu-item v-for="v in item.children" :key="`${v.component}`">
            {{ v.meta?.title }}
          </a-menu-item>
        </a-sub-menu>
      </template>
    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { getRouters } from "@/api/service/system/menu";
import { navItem } from "@/api/service/system/types";
import translate from "@/hook/useTranslate";
import { computed, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { pageSetting } from "./bus";
import iconMap from "./icons";
import logo from "./logo";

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

const onClickMenuItem = async (item: navItem) => {
  console.log(item);

  // currentNavigation.value = item;
  // router.push({
  //   path: `/${item.component}/`
  // });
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
    useKeys.value.push(router.currentRoute.value.name?.toString() || "");
  },
  {
    deep: true,
    immediate: true
  }
);
</script>

<style></style>
