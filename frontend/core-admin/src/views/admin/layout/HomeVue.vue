<template>
  <a-layout class="main-layout">
    <a-layout>
      <a-layout-header class="px-16 layout-header">
        <div class="flex justify-between align-center h-100">
          <div class="text-center">
            <img fit="fill" :preview="false" :src="pageSetting.logo" height="40" />
          </div>
          <HeaderRight />
        </div>
      </a-layout-header>
      <KeepAlive>
        <a-layout>
          <a-layout-sider :width="240">
            <SidebarVue />
          </a-layout-sider>
          <a-layout-content>
            <div class="pb-12">
              <a-breadcrumb>
                <a-breadcrumb-item> <IconHome /></a-breadcrumb-item>
                <a-breadcrumb-item v-for="item in breadcrumbItems" :key="item.id">
                  {{ item.meta.title }}
                </a-breadcrumb-item>
              </a-breadcrumb>
            </div>

            <router-view></router-view>
          </a-layout-content>
        </a-layout>
      </KeepAlive>
    </a-layout>
  </a-layout>
  <!-- 用户设置 -->
  <user-setting />
  <UpdateExcel></UpdateExcel>
</template>

<script lang="ts" setup>
import { getDetails } from "@/api/service/store/store";
import { getUserProfile } from "@/api/service/user";
import { setLang } from "@/i18n";
import { setUserInfo } from "@/store/modules/user/utils";
import { onMounted } from "vue";
import UpdateExcel from "../function/excel/UpdateExcel.vue";
import HeaderRight from "./components/HeaderRight.vue";
import UserSetting from "./settings/user-setting/UserSetting.vue";
import { pageSetting } from "./settings/user-setting/bus";
import SidebarVue from "./sidebar/SidebarVue.vue";
import { breadcrumbItems } from "./sidebar/data";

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

onMounted(async () => {
  await initLang();
  getPageSetting();
});
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
  overflow-y: hidden;
  .layout-header {
    position: sticky;
    top: 0;
    background: white !important;
    z-index: 100;
    border-bottom: 1px solid #ddd;
  }
  :deep(.arco-layout-header) {
    height: 64px;
  }
}

.main-layout :deep(.arco-layout-content) {
  font-size: 14px;
  background: var(--color-neutral-2);
  padding: 16px;
  height: calc(100vh - 64px);
  overflow-y: auto;
}
::v-deep(.arco-layout-sider) {
  border-right: 1px solid #ddd;
  height: calc(100vh - 64px);
}
</style>
