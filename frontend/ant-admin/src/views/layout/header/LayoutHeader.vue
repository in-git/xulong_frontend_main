<template>
  <div class="flex justify-between align-center">
    <div>标题</div>
    <div class="flex gc-4">
      <Icon color="#1677FF">
        <SettingFilled />
      </Icon>
      <Icon>
        <UserOutlined />
      </Icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { SettingFilled } from '@ant-design/icons-vue';
</script>

<style lang="scss" scoped></style>
