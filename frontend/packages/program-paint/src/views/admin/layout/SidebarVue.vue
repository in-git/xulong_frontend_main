<template>
  <div>
    <div class="text-center">
      <a-image fit="fill" :preview="false" :src="logURL" width="300" />
    </div>
    <a-menu :default-selected-keys="['首页']">
      <a-menu-item @click="onClickMenuItem(home)" key="首页">
        {{ t["首页"] }}
      </a-menu-item>
      <template v-for="item in comMenus">
        <a-sub-menu v-if="item.children.length > 1">
          <template #title> {{ t[item.meta.title] }} </template>
          <template :key="n.meta.title" v-for="n in item.children">
            <a-menu-item @click.stop="onClickMenuItem(n)">
              {{ t[n.meta.title] }}
            </a-menu-item>
          </template>
        </a-sub-menu>
        <a-menu-item :key="item.meta.title" v-else @click="onClickMenuItem(item)">
          {{ t[item.meta.title] }}
        </a-menu-item>
      </template>
    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { getRouters } from "@/api/service/system/menu";
import { navItem } from "@/api/service/system/types";
import { currentNavigation } from "@/data/bus/system";
import translate from "@/hook/useTranslate";
import { importAssets } from "@/utils/utils";
import { watch } from "vue";
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
const router = useRouter();
const t = translate("菜单");
const logURL = importAssets("/image/logo.jpg");
const menuList = ref([] as Array<any>);

const home: navItem = {
  path: "/",
  hidden: false,
  component: "home/home/index",
  children: [
    {
      name: "Station",
      path: "station",
      hidden: false,
      component: "station/station/index",
      meta: {
        title: "首页",
        icon: "form",
        noCache: true,
      },
    },
  ],
  meta: {
    title: "首页",
    icon: "form",
    noCache: true,
  },
  alwaysShow: false,
  name: "",
  redirect: "",
};

const treeSet = (arr: Array<any>) => {
  return arr.filter((item) => {
    if (item.path == "/") {
      item.meta = item.children[0].meta;
      item.component = item.children[0].component;
    }
    if (item.children) {
      treeSet(item.children);
    }
    if (!item.hidden) return item;
  });
};
onMounted(() => {
  getRouters().then((res) => {
    if (res.code === 200) menuList.value = treeSet(res.data);
  });
});
const comMenus = computed(() => {
  return menuList.value.sort((a, b) => {
    return a.orderNum - b.orderNum;
  });
});

const onClickMenuItem = async (item: navItem) => {
  currentNavigation.value = item;
  console.log(item);

  router.push({
    path: "/home/",
    query: {
      module: item.component.split("/")[1],
    },
  });
};
</script>

<style lang="scss" scoped></style>
