<template>
  <div class="flex justify-between align-center">
    <div>标题</div>
    <div class="flex gc-4">
      <Icon color="#1677FF" tips="设置" @click="showPageSetting">
        <SettingFilled />
      </Icon>
      <Icon>
        <div class="flex gc-4 text-14" @click="showUserCenter = true">
          <UserOutlined />
          <span>Admin</span>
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
import { SettingFilled } from '@ant-design/icons-vue';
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
