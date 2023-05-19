<template>
  <div>
    <div class="text-center">
      <a-image fit="fill" :preview="false" :src="logURL" width="300" />
    </div>
    <a-menu :default-selected-keys="['1']">
      <div v-for="item in menuList">
        <a-sub-menu
          :title="t[item.meta.title]"
          :key="item.meta.title"
          v-if="item.name"
          v-show="!item.hidden"
        >
          <a-menu-item
            :key="m.meta.title"
            @click="onClickMenuItem(m)"
            v-for="(m, n) in item.children"
          >
            {{ t[m.meta.title] }}
          </a-menu-item>
        </a-sub-menu>
        <a-menu-item
          v-if="!item.name"
          :key="getTitle(item)"
          @click="onClickMenuItem(item.children[0])"
          v-show="!item.hidden"
        >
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
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";

const t = translate("菜单");
const router = useRouter();
const logURL = importAssets("/image/logo.jpg");
const menuList = ref([] as Array<any>);
onMounted(() => {
  getRouters().then((res) => {
    if (res.code === 200) {
      console.log(res.data);

      // menuList.value = treeSet(res.data);
      menuList.value = res.data;
    }
  });
});

const onClickMenuItem = async (item: navItem) => {
  currentNavigation.value = item;
  router.push({
    path: "/home/",
    query: {
      module: item.component.split("/")[1],
    },
  });
};

const getTitle = (item: any) => {
  return item.children[0].meta.title;
};
</script>

<style lang="scss" scoped></style>
