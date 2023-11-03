<template>
  <div v-auth="userInfo" class="setting-logo" @click="pageSetting = true">
    <IconSettings :size="24"></IconSettings>
  </div>

  <x-drag
    v-if="pageSetting"
    id="setting-page"
    class="setting-page shadow"
    icon="gear"
    @onClose="pageSetting = false"
  >
    <a-card :bordered="false" :body-style="{ padding: '8px 16px' }">
      <Development />
    </a-card>
  </x-drag>
</template>

<script setup lang="ts">
  import { getUserInfo } from '@/store/modules/user/utils';
  import XDrag from '@/components/drag/index.vue';
  import { pageSetting } from '.';
  import Development from './pagesetting/Development.vue';

  const userInfo = getUserInfo();
</script>

<style lang="scss" scoped>
  %position {
    right: 80px;
    position: absolute;
    z-index: 40;
  }
  .setting-logo {
    @extend %position;
    height: 48px;
    bottom: 72px;
  }
  .setting-page {
    @extend %position;
    width: 300px;
    height: 400px;
    bottom: 140px;
    background-color: white;
    border-radius: $radius-small;
  }
  .card {
    border: 1px solid #eee;
  }
  .page-header {
    background-color: #333;
    line-height: 42px;
    color: white;
    border-top-left-radius: $radius-small;
    border-top-right-radius: $radius-small;
  }
</style>
