<template>
  <div class="pt-4">
    <a-card :bordered="false" :body-style="{ padding: 0 }">
      <div class="h-[100%] head px-4 py-2">
        <div class="flex gap-2 items-center justify-between w-[100%] text-[12px]">
          <div class="flex items-center user-info" v-if="info">
            <div class="system__icon">
              <ExpandOutlined />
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
                    <RouterLink to="/user-center">个人中心</RouterLink>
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

const userStore = useUserStore();

const info = computed(() => userStore.$state.userInfo);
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
