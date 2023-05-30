<template>
  <div>
    <div class="text-center">
      <img fit="fill" :preview="false" :src="logURL" class="w-100" />
    </div>
    <a-menu :selectKeys="useKeys">
      <div v-for="item in menuList">
        <a-sub-menu
          :title="t[item.meta.title]"
          :key="item.meta.title"
          v-if="item.name"
          v-show="!item.hidden"
        >
          <template #icon>
            <component :is="getIcon(item.meta.icon)"></component>
          </template>
          <a-menu-item
            :key="m.meta.title"
            @click="onClickMenuItem(m)"
            v-for="(m, n) in item.children"
          >
            <template #icon>
              <component :is="getIcon(m.meta.icon)"></component>
            </template>
            {{ t[m.meta.title] }}
          </a-menu-item>
        </a-sub-menu>
        <a-menu-item
          v-if="!item.name"
          :key="getTitle(item)"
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
import { getRouters } from "@/api/service/system/menu";
import { navItem } from "@/api/service/system/types";
import { currentNavigation } from "@/data/bus/system";
import translate from "@/hook/useTranslate";
import { importAssets } from "@/utils/utils";
import { onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";

const t = translate("菜单");
const router = useRouter();
const logURL = importAssets("/image/logo.jpg");

const useKeys = ref(["绑定下发"]);
const menuList = ref([] as Array<any>);
import iconMap from "./icons";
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

const getTitle = (item: any) => {
  return item.children[0].meta.title;
};
const getIcon = (icon: string) => {
  return iconMap[icon];
};
watch(
  router.currentRoute,
  () => {
    const componentName: any = router.currentRoute.value.query.module;
    if (!componentName) return;
    console.log(componentName);

  },
  {
    deep: true,
  }
);
</script>
