<template>
  <div class="core-head h-100 px-12">
    <a-flex :gap="8" :align="'center'">
      <a-breadcrumb>
        <a-breadcrumb-item>
          <HomeFilled />
          Home
        </a-breadcrumb-item>
        <a-breadcrumb-item>
          <a :key="routerInfo.path">{{ routerInfo.title }}</a>
        </a-breadcrumb-item>
      </a-breadcrumb>
    </a-flex>
    <div class="flex gc-4">
      <Icon color="#1677FF" tips="设置" @click="showPageSetting">
        <SettingFilled />
      </Icon>
      <a-popover trigger="click" placement="bottomLeft" :overlayStyle="{ padding: 0, margin: 0 }">
        <Icon>
          <div class="flex gc-6 align-center text-14" @click="showUserCenter = true">
            <UserOutlined />
            <span>{{ userStore.$state.userInfo.userName }}</span>
            <DownOutlined class="text-12" />
          </div>
        </Icon>
        <template #content>
          <UserCenter @close="showUserCenter = false"></UserCenter>
        </template>
      </a-popover>
    </div>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { openWin } from '@/data/config/window';
import useUserStore from '@/store/user';
import PageSetting from '@/views/page/setting/PageSetting.vue';
import { SettingFilled } from '@ant-design/icons-vue';
import { routerInfo } from '../layout';
import UserCenter from './user-center/UserCenter.vue';
const userStore = useUserStore();
const showUserCenter = ref(false);

const showPageSetting = () => {
  openWin({
    title: '设置中心',
    z: 0,
    component: markRaw(PageSetting),
  });
};
</script>

<style lang="scss" scoped>
.core-head {
  border-bottom: 1px solid #eee;
}
</style>
