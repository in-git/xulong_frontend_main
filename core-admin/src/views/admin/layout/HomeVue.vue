<template>
  <a-layout class="main-layout" :class="pageForm.theme">
    <a-layout-header class="px-16 layout-header">
      <div class="flex justify-between align-center h-100">
        <div class="text-center">
          <img fit="fill" :preview="false" :src="pageForm.logo" height="40" />
        </div>
        <HeadRight />
      </div>
    </a-layout-header>

    <a-layout>
      <a-layout-sider :width="240" :theme="pageForm.theme">
        <SidebarVue />
      </a-layout-sider>
      <a-layout-content class="drawer relative">
        <div class="nav-top">
          <a-breadcrumb>
            <a-breadcrumb-item> <IconHome /></a-breadcrumb-item>
            <a-breadcrumb-item v-for="item in breadcrumbItems" :key="item.id">
              {{ tc[item.meta?.title] || item.meta?.title }}
            </a-breadcrumb-item>
          </a-breadcrumb>
          <NavBar class="py-12" />
        </div>
        <router-view></router-view>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script lang="ts" setup>
import { getDetails } from "@/api/service/store/store";
import { setProfile } from "@/api/service/user/utils";
import translate from "@/hook/useTranslate";
import { setLang } from "@/i18n";
import { systemStore } from "@/store/modules/system/system";
import { onMounted } from "vue";
import { getToken } from "@/store/modules/user/utils";
import NavBar from "./NavBar.vue";
import HeadRight from "./head/HeadRight.vue";
import { pageForm } from "./head/user-setting/bus";
import SidebarVue from "./sidebar/SidebarVue.vue";
import { breadcrumbItems } from "./sidebar/data";

const tc = translate("菜单");

const sysStore = systemStore();
// const initLang = async () => {
//   if (sysStore.$state.language.local) {
//     setLang(sysStore.$state.language.local);
//   } else {
//     setProfile();
//   }
// };
/**
 * 注释:初始化页面设置
 *
 * */
const getPageSetting = async () => {
  const result = await getDetails();
  if (!result.data) return;
  const { logo, title, theme } = JSON.parse(result.data);
  pageForm.value.logo = logo;
  pageForm.value.theme = theme || "dark";
  pageForm.value.title = title ?? "ESL";
  document.title = title || "ESL";
};

onMounted(async () => {
  // await initLang();

  if (getToken()) getPageSetting();
});
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
  overflow-y: hidden;
  z-index: 100;
  .layout-header {
    position: sticky;
    top: 0;
    z-index: 100;
    border-bottom: 1px solid #ddd;
  }
  :deep(.arco-layout-header) {
    height: 64px;
  }
}
.drawer {
  z-index: 100;
}
.main-layout :deep(.arco-layout-content) {
  font-size: 14px;
  background: var(--color-neutral-2);
  padding: 8px;
  padding-top: 0;
  height: calc(100vh - 64px);
  overflow-y: auto;
}
::v-deep(.arco-layout-sider) {
  border-right: 1px solid #ddd;
  height: calc(100vh - 64px);
}
.dark {
  background-color: var(--color-neutral-10);
}
.light {
  background-color: white;
}
.nav-top {
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 8px;
  background-color: white;
}
</style>
