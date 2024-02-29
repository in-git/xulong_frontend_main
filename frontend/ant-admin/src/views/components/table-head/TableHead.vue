<template>
  <a-card>
    <h4 class="text-bold text-16 mb-12">Filed list</h4>
    <a-flex justify="space-between" :align="'center'">
      <div class="flex gc-8">
        <a-button type="primary" ghost @click="create">
          <PlusOutlined />
        </a-button>
        <a-input-search :placeholder="placeholder" @search="search" allow-clear></a-input-search>
      </div>
      <div class="flex gc-8">
        <a-button type="link" @click="setting">
          <template #icon>
            <SettingFilled />
          </template>
          Setting
        </a-button>
        <slot></slot>
      </div>
    </a-flex>
  </a-card>
</template>

<script setup lang="ts">
import { PlusOutlined, SettingFilled } from '@ant-design/icons-vue';

withDefaults(
  defineProps<{
    placeholder?: string;
  }>(),
  {
    placeholder: 'Please input keyword',
  },
);
const emit = defineEmits(['setting', 'search', 'create']);
const setting = () => {
  emit('setting');
};
const search = () => {
  emit('search');
};
const create = () => {
  emit('create');
};
</script>

<style lang="scss" scoped></style>
