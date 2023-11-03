<template>
  <div
    v-if="showUserModal"
    v-draggable="true"
    class="user-setting p-16 h-100 flex flex-col gr-6"
  >
    <div class="flex justify-between align-center" data-drag>
      <div>{{ t['个人中心'] }}</div>
      <div class="close-button px-12" @click="showUserModal = false">
        {{ t['关闭'] }}
      </div>
    </div>
    <div class="flex-1 flex">
      <div class="x-tabs flex-col flex gr-4">
        <div
          v-for="item in tabs"
          :key="item.index"
          class="tab-item"
          :class="{ active: current.index === item.index }"
          @click="selectTab(item)"
        >
          <component :is="item.icon" class="mr-12"></component>
          {{ item.text }}
        </div>
      </div>
      <component :is="current.component" class="flex-1"></component>
    </div>
  </div>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';
  import { IconGoogle, IconLock, IconUser } from '@arco-design/web-vue/es/icon';
  import { markRaw, ref } from 'vue';
  import { showUserModal } from '../bus';
  import BaseSetting from './BaseSetting.vue';
  import PageSetting from './PageSetting.vue';
  import Password from './Password.vue';

  const t = translate('用户管理');

  type Tab = {
    text: string;
    index: number;
    component: any;
  };
  const current = ref<Tab>({
    index: 0,
    component: markRaw(BaseSetting),
    text: t.value['基础配置'],
  });

  const tabs = [
    {
      text: t.value['基础配置'],
      index: 0,
      component: markRaw(BaseSetting),
      icon: markRaw(IconUser),
    },
    {
      text: t.value['密码配置'],
      index: 1,
      component: markRaw(Password),
      icon: markRaw(IconLock),
    },
    {
      text: t.value['网页配置'],
      index: 3,
      component: markRaw(PageSetting),
      icon: markRaw(IconGoogle),
    },
  ];

  const selectTab = (item: Tab) => {
    current.value = item;
  };
</script>

<style lang="scss" scoped>
  $hh: 32px;
  .user-setting {
    width: 700px;
    position: fixed;
    height: 500px;
    left: calc(50% - 350px);
    top: calc(50% - 250px);
    background-color: white;
    box-shadow: 0 0 25px #808080b4;
    border-radius: 8px;
    z-index: 1000;
  }
  .x-tabs {
    line-height: $hh;
    height: $hh;
    white-space: nowrap;
    .tab-item {
      white-space: nowrap;
      cursor: pointer;
      padding-right: 24px;
      border-radius: 4px;
      color: #999;
    }
    .active {
      color: $primary;
      font-weight: bold;
    }
  }
  .close-button {
    line-height: $hh;
    height: $hh;
    color: #f34e85;
    border-radius: 4px;
    cursor: pointer;
  }
</style>
