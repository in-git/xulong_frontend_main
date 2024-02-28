<template>
  <div class="flex justify-between align-center h-100">
    <a-flex :gap="8" :align="'center'">
      <Icon @click="collapsed = !collapsed">
        <MenuUnfoldOutlined v-if="collapsed" />
        <MenuFoldOutlined v-else />
      </Icon>
      <a-breadcrumb>
        <a-breadcrumb-item>Home</a-breadcrumb-item>
        <a-breadcrumb-item><a>Application Center</a></a-breadcrumb-item>
      </a-breadcrumb>
    </a-flex>
    <div class="flex gc-4">
      <Icon color="#1677FF" tips="设置" @click="showPageSetting">
        <SettingFilled />
      </Icon>
      <Icon>
        <div class="flex gc-4 text-14" @click="showUserCenter = true">
          <UserOutlined />
          <span>User</span>
          <DownOutlined />
        </div>
        <!-- Components -->
        <template #dropdown>
          <Transition name="slide-fade">
            <UserCenter v-if="showUserCenter" @close="showUserCenter = false"></UserCenter>
          </Transition>
        </template>
      </Icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { openWin } from '@/data/config/window';
import PageSetting from '@/views/page/setting/PageSetting.vue';
import { MenuFoldOutlined, MenuUnfoldOutlined, SettingFilled } from '@ant-design/icons-vue';
import { collapsed } from '../layout';
import UserCenter from './user-center/UserCenter.vue';
const showUserCenter = ref(false);

const showPageSetting = () => {
  openWin({
    title: '设置中心',
    z: 0,
    component: markRaw(PageSetting),
  });
};
</script>

<style lang="scss" scoped></style>
