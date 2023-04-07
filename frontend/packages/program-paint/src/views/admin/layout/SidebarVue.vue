<template>
  <div>
    <div class="logo"><img :src="avatarUrl" class="w-100" /></div>
    <a-menu>
      <a-menu-item> {{ t['首页'] }} </a-menu-item>
      <template v-for="item in comMenus">
        <a-sub-menu v-if="item.children.length > 1">
          <template #title> {{ t[item.meta.title] }} </template>
          <template :key="n.id" v-for="n in item.children">
            <a-menu-item @click.stop="onClickMenuItem(n)">
              {{ t[n.meta.title] }}
            </a-menu-item>
          </template>
        </a-sub-menu>
        <a-menu-item :key="item.id" v-else @click="onClickMenuItem(item)">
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
import { computed, onMounted, ref } from "vue";

const t = translate("菜单");
const avatarUrl = importAssets("/image/logo.jpg");
const menuList = ref([] as Array<any>);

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
    menuList.value = treeSet(res.data);
  });
});
const comMenus = computed(() => {
  return menuList.value.sort((a, b) => {
    return a.orderNum - b.orderNum;
  });
});

const onClickMenuItem = async (item: navItem) => {
  currentNavigation.value = item;
  console.log(item.component);
};
</script>

<style lang="scss" scoped>
.logo {
  background-color: #999 !important;
  height: 100px;
}
</style>
