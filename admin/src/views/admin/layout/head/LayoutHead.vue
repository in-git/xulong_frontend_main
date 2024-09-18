<template>
  <div class="pt-4">
    <a-card :bordered="false" :body-style="{ padding: 0 }">
      <div class="h-[100%] head px-4 py-2">
        <div class="flex gap-2 items-center justify-between w-[100%] text-[12px]">
          <div class="flex items-center user-info" v-if="info">
            <div class="system__icon" @click="changeStyle">
              <CompressOutlined />
            </div>
            <a-divider type="vertical"></a-divider>
            账号信息：
            <span class="text-gray-400">用户：</span>
            <span>{{ info.userName }}</span>
            <a-divider type="vertical"></a-divider>
            <span class="text-gray-400">门店编码：</span>
            <span>{{ info.storeNo }}</span>
            <a-divider type="vertical"></a-divider>
            <span class="text-gray-400">
              <GlobalOutlined />
              语言：
            </span>
            {{ info.lang }}
            <a-divider type="vertical"></a-divider>
            <span class="text-gray-400">平台：</span>
            <span>
              {{ info.platform }}
            </span>
          </div>
          <div class="flex items-center">
            <a-tooltip title="页面组件大小">
              <a-switch
                :checked-value="'middle'"
                :checked-children="'中'"
                :un-checked-children="'小'"
                :un-checked-value="'small'"
                @change="setComponentSize"
                v-model:checked="pageStore.$state.componentSize"
              ></a-switch>
            </a-tooltip>
            <a-divider type="vertical"></a-divider>
            <Lang />
            <a-divider type="vertical"></a-divider>
            <SysTheme></SysTheme>
            <a-divider type="vertical"></a-divider>
            <a-popover placement="bottomRight" trigger="click">
              <div class="system__icon">
                <UserOutlined />
              </div>
              <template #content>
                <a-menu>
                  <a-menu-item key="user-center">
                    <RouterLink to="/index/user-center">个人中心</RouterLink>
                  </a-menu-item>
                  <a-menu-item key="logout" danger @click="logoff">退出登录</a-menu-item>
                </a-menu>
              </template>
            </a-popover>
          </div>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { logoff } from '@/api/modules/user/utils';
import Lang from './lang/Lang.vue';
import useUserStore from '@/store/user';
import SysTheme from './SysTheme.vue';
import usePageStore from '@/store/pages';
import { pageTheme } from '@/initial';

const userStore = useUserStore();
const pageStore = usePageStore();
const info = computed(() => userStore.$state.userInfo);

const setComponentSize = (value: any) => {
  pageTheme.value.componentSize = value;
};

const changeStyle = () => {
  pageStore.$state.sidebarStyle = 'float';
};
</script>

<style lang="scss" scoped>
.user-info {
  line-height: 24px;
  height: 24px;
}

.ant-menu {
  border: none !important;
}
</style>
