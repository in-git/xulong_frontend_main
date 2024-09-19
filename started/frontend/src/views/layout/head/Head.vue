<template>
  <a-flex :gap="4" justify="space-between" :align="'center'" class="px-12">
    <div class="text-[1.5rem] font-bold">项目</div>
    <Icon class="cursor-pointer">
      <UserOutlined />
    </Icon>
  </a-flex>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { UserOutlined } from '@ant-design/icons-vue';
</script>

<style lang="scss" scoped></style>
