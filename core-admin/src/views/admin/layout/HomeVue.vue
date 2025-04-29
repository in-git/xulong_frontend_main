<template>
  <div>
    <a-layout class="main-layout">
      <a-layout-header class="px-4 layout-header items-center" :class="pageForm.theme">
        <div class="flex justify-between items-center h-full">
          <img fit="fill" :preview="false" :src="pageForm.logo" height="40" />
          <HeadRight />
        </div>
      </a-layout-header>

      <a-layout class="h-full">
        <a-layout-sider style="height: 100%; overflow: auto" :width="240" :theme="pageForm.theme">
          <SidebarVue />
        </a-layout-sider>
        <a-layout-content class="drawer relative">
          <div class="nav-top">
            <a-breadcrumb>
              <a-breadcrumb-item>
                <IconHome />
              </a-breadcrumb-item>
              <a-breadcrumb-item v-for="item in breadcrumbItems" :key="item.id">
                {{ tc[item.meta?.title] || item.meta?.title }}
              </a-breadcrumb-item>
            </a-breadcrumb>
            <NavBar class="py-4" />
          </div>
          <router-view></router-view>
        </a-layout-content>
      </a-layout>
    </a-layout>
  </div>
</template>

<script lang="ts" setup>
import { getDetails } from "@/api/service/store/store";

import { getToken } from "@/store/modules/user/utils";
import NavBar from "./NavBar.vue";
import HeadRight from "./head/HeadRight.vue";
import SidebarVue from "./sidebar/SidebarVue.vue";
import { breadcrumbItems } from "./sidebar/data";
import { pageForm } from "../service/user-setting/bus";

const tc = translate("菜单");

const getPageSetting = async () => {
  const result = await getDetails();
  if (!result.data) return;
  const { logo, title, theme, stock } = JSON.parse(result.data);
  pageForm.value.logo = logo;
  pageForm.value.stock = stock || 0;
  pageForm.value.theme = theme || "dark";

  pageForm.value.title = title ?? "ESL";
  document.title = title || "ESL";
};

onMounted(async () => {
  if (getToken()) getPageSetting();
});
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
  overflow-y: hidden;

  .layout-header {
    position: sticky;
    top: 0;
    border-bottom: 1px solid #ddd;
  }

  :deep(.arco-layout-header) {
    height: 48px;
  }

  :deep(.arco-layout-content) {
    font-size: 14px;
    padding: 0 8px 0 8px;
    height: calc(100vh - 48px);
    overflow-y: auto;
  }
}

.drawer {
  z-index: 100;
}

::v-deep(.arco-layout-sider) {
  border-right: 1px solid #ddd;
  height: calc(100vh - 64px);
}

.light {
  background-color: white;
}

.dark {
  background-color: #222;
}

.nav-top {
  position: sticky;
  top: 0;
  z-index: 100;
  background-color: white;
  padding-top: 8px;
}
</style>
