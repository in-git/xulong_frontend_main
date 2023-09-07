<template>
  <a-layout class="main-layout">
    <a-layout-sider
      :collapsible="false"
      :width="280"
      :resize-directions="['right']"
      style="max-width: 600px; min-width: 150px"
      v-show="collapsed"
    >
      <SidebarVue />
      <!-- trigger -->
      <template #trigger="{ collapsed }">
        <IconCaretRight v-if="collapsed"></IconCaretRight>
        <IconCaretLeft v-else></IconCaretLeft>
      </template>
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="px-16 layout-header">
        <div class="flex justify-between align-center">
          <div class="flex flex-s gc-4">
            <icon-menu-fold
              v-if="collapsed"
              class="cursor-pointer"
              @click="collapsed = !collapsed"
              :size="18"
            />
            <icon-menu-unfold
              v-else
              class="cursor-pointer"
              @click="collapsed = !collapsed"
              :size="18"
            />
            {{ t[currentNavigation.meta.title] }}
          </div>
          <!-- 右侧 -->
          <HeaderRight />
        </div>
      </a-layout-header>
      <a-layout>
        <a-layout-content>
          <a-card :bordered="false">
            <component :is="realComponent"></component>
          </a-card>
        </a-layout-content>
      </a-layout>
    </a-layout>
  </a-layout>
  <!-- 用户设置 -->
  <user-setting />
  <!-- <UpdateExcel></UpdateExcel> -->
</template>
<script lang="ts" setup>
import { IconCaretRight, IconCaretLeft } from "@arco-design/web-vue/es/icon";
import SidebarVue from "./SidebarVue.vue";
import { currentNavigation } from "@/data/bus/system";
import { defineAsyncComponent, markRaw, ref } from "vue";
import { watch } from "vue";
import HeaderRight from "./components/HeaderRight.vue";
import { onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import translate from "@/hook/useTranslate";
import { getUserProfile } from "@/api/service/user";
import { setLang } from "@/i18n";
import { setUserInfo } from "@/store/modules/user/utils";
import UserSetting from "./user-setting/UserSetting.vue";
import { getDetails } from "@/api/service/store/store";
import { pageSetting } from "./bus";
import UpdateExcel from "../function/excel/UpdateExcel.vue";

const t = translate("菜单");
const route = useRoute();
const router = useRouter();
const realComponent = ref();
const collapsed = ref(true);

/* 批量导入组件 */
const localComponents: Record<string, any> = import.meta.glob(
  "../service/**/*.vue"
);

/**
 * 注释: 初始化语言
 *
 * */
const initLang = async () => {
  const userInfo = await getUserProfile();
  const { lang } = userInfo.data.user;
  setUserInfo(userInfo.data.user);
  setLang(lang);
};
/**
 * 注释:初始化页面设置
 *
 * */
const getPageSetting = async () => {
  const result = await getDetails();
  if (!result.data) return;
  const { logo, title } = JSON.parse(result.data);

  pageSetting.value.logo = logo;
  pageSetting.value.title = title ?? "ESL";
  document.title = title || "ESL";
};
let components: any = {};
Object.keys(localComponents).forEach((key) => {
  //匹配.vue结尾的文件名
  const match: RegExpMatchArray | null = key.match(/[\w]+(?=.vue)/);
  if (!match) return;
  //组件名
  const name: string = match[0];
  //组件实例
  const path: any = localComponents[key];
  const component: any = defineAsyncComponent(path);
  //全局注册
  components[name] = component;
});

onMounted(() => {
  initLang();
  getPageSetting();
  const componentName: string = route.query.module as string;
  if (!componentName) {
    router.push("/home?module=home");
    return;
  }
  realComponent.value = markRaw(components[componentName]);
});

watch(
  router.currentRoute,
  () => {
    const componentName: any = router.currentRoute.value.query.module;
    if (!componentName) return;
    realComponent.value = markRaw(components[componentName]);
  },
  {
    deep: true,
  }
);
</script>
<style scoped lang="scss">
.main-layout {
  height: 100vh;
  background: var(--color-fill-2);
  border: 1px solid var(--color-border);
  .layout-header {
    // background-color: #232324 !important;
    // color: white;
    color: var(--color-text-1);
    position: sticky;
    top: 0;
    z-index: 100;
  }
}
.main-layout v:deep(.arco-layout-sider) .logo {
  height: 32px;
}
.main-layout :deep(.arco-layout-header) {
  height: 64px;
  line-height: 64px;
  background: var(--color-bg-3);
}
.main-layout :deep(.arco-layout-footer) {
  height: 48px;
  font-weight: 400;
  font-size: 14px;
  line-height: 48px;
}
.main-layout :deep(.arco-layout-content) {
  font-weight: 400;
  font-size: 14px;
  background: var(--color-neutral-2);
  padding: 16px;
}
</style>
