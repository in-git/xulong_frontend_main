<template>
  <div class="flex justify-between align-center">
    <div>标题</div>
    <div class="flex gc-4">
      <Icon color="#1677FF" tips="设置" @click="showPageSetting = true">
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
  <Transition name="slide-fade">
    <PageSettingVue @close="showPageSetting = false" v-if="showPageSetting"></PageSettingVue>
  </Transition>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import PageSettingVue from '@/views/page/setting/PageSetting.vue';
import { SettingFilled } from '@ant-design/icons-vue';
import UserCenter from './user-center/UserCenter.vue';

const showUserCenter = ref(false);

const showPageSetting = ref(false);
</script>

<style lang="scss" scoped></style>
