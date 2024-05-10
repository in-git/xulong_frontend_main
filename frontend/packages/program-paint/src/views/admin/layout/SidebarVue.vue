<template>
  <div>
    <div class="text-center p-8">
      <img fit="fill" :preview="false" :src="comLogo" class="w-100" height="80" @load="load" />
    </div>
    <a-menu :selected-keys="useKeys">
      <div v-for="(item, key) in menuList" :key="key">
        <a-menu-item v-if="item.meta && item.meta.link">
          <template #icon>
            <icon-link />
          </template>
          <a :href="item.meta.link" target="_blank"> {{ item.meta.title }}</a>
        </a-menu-item>
        <a-sub-menu
          v-else-if="item.name"
          v-show="!item.hidden"
          :key="item.meta.path"
          :title="t[item.meta.title] || item.meta.title"
        >
          <template #icon>
            <component :is="getIcon(item.meta.icon)"></component>
          </template>
          {{ item }}
          <a-menu-item
            v-for="m in item.children"
            v-show="!m.hidden"
            :key="m.component"
            @click="onClickMenuItem(m)"
          >
            <template #icon>
              <div class="icon">
                <component :is="getIcon(m.meta.icon)"></component>
              </div>
            </template>

            <a-menu-item v-if="m.meta && m.meta.link">
              <template #icon>
                <icon-link />
              </template>
              <a :href="m.meta.link" target="_blank"> {{ m.meta.title }}</a>
            </a-menu-item>

            <span v-else>
              {{ t[m.meta.title] || m.meta.title }}
            </span>
          </a-menu-item>
        </a-sub-menu>

        <a-menu-item
          v-else
          v-show="!item.hidden"
          :key="getPath(item)"
          @click="onClickMenuItem(item.children[0])"
        >
          <template #icon>
            <component :is="getIcon(item.children[0].meta.icon)"></component>
          </template>
          {{ t[item.children[0].meta.title] || item.children[0].meta.title }}
        </a-menu-item>
      </div>

      <a-menu-item v-if="userInfo.platform === 'YI_JIE_TONG'">
        <template #icon>
          <icon-link />
        </template>
        <a href="https://pricetag.ejtjq.com/#/ad/image">LCD管理</a>
      </a-menu-item>
    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { Routers } from "@/api/service/system/types";
import { currentNavigation } from "@/data/bus/system";
import translate from "@/hook/useTranslate";
import { getUserInfo } from "@/store/modules/user/utils";
import { menuList } from "@/views/login/routers";
import { computed, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { pageSetting } from "./bus";
import iconMap from "./icons";
import logo from "./logo";

const t = translate("菜单");
const router = useRouter();
const loading = ref(false);
const userInfo = getUserInfo();

const comLogo = computed(() => {
  return pageSetting.value.logo || logo;
});

const load = () => {
  loading.value = false;
};
const useKeys = ref<string[]>([]);

const onClickMenuItem = async (item: Routers) => {
  currentNavigation.value = item;
  if (router.hasRoute(item.component)) {
    router.push({
      path: `/${item.component}/`
    });
  }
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

<style lang="scss" scoped>
a {
  display: inline-block;
  width: 100%;
  height: 100%;
}
</style>
