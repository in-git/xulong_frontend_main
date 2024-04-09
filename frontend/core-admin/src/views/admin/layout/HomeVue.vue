<template>
  <a-layout class="main-layout">
    <a-layout>
      <a-layout-header class="px-16 layout-header">
        <div class="flex justify-between align-center h-100">
          <div class="text-center p-8">
            <img
              v-if="!collapsed"
              fit="fill"
              :preview="false"
              :src="comLogo"
              height="40"
              @load="error"
            />
          </div>
          <HeaderRight />
        </div>
      </a-layout-header>
      <KeepAlive>
        <a-layout>
          <a-layout-sider :collapsed="collapsed" :width="280">
            <SidebarVue />
          </a-layout-sider>
          <a-layout-content>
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
import { computed, onMounted, ref } from "vue";
import UpdateExcel from "../function/excel/UpdateExcel.vue";
import SidebarVue from "./SidebarVue.vue";
import { collapsed, pageSetting } from "./bus";
import HeaderRight from "./components/HeaderRight.vue";
import logoPng from "./logo";
import UserSetting from "./user-setting/UserSetting.vue";

const loading = ref(false);
const comLogo = computed(() => {
  return pageSetting.value.logo || logoPng;
});
const error = () => {
  loading.value = false;
};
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
  .layout-header {
    position: sticky;
    top: 0;
    background: white !important;
    z-index: 100;
    border-bottom: 1px solid #ddd;
  }
}

.main-layout :deep(.arco-layout-header) {
  height: 64px;
  background: var(--color-neutral-1);
}

.main-layout :deep(.arco-layout-content) {
  font-size: 14px;
  background: var(--color-neutral-2);
  padding: 8px;
}
::v-deep(.arco-layout-sider) {
  border-right: 1px solid #ddd;
  max-height: calc(100vh - 64px);
  overflow-y: auto;
}
</style>
