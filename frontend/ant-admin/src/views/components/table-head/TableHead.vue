<template>
  <a-card class="mb-12">
    <h4 class="text-bold text-16 mb-12">Filed list</h4>
    <a-flex justify="space-between" :align="'center'">
      <slot name="search">
        <div class="flex gc-8 align-center">
          <a-button type="primary" ghost @click="emit('create')">
            <PlusOutlined />
          </a-button>
          <a-divider type="vertical"></a-divider>
          <a-input-search
            v-model:value="searchText"
            :placeholder="placeholder"
            @search="emit('search')"
            allow-clear
          ></a-input-search>

          <a-button type="link" @click="emit('reset')">
            <ReloadOutlined />
          </a-button>
        </div>
      </slot>

      <div class="flex gc-8">
        <slot></slot>
      </div>
    </a-flex>
  </a-card>
</template>

<script setup lang="ts">
import { PlusOutlined, ReloadOutlined } from '@ant-design/icons-vue';

const searchText = ref<string>('');
const props = withDefaults(
  defineProps<{
    placeholder?: string;
    keyword: string | number;
  }>(),
  {
    placeholder: 'Please input keyword',
  },
);
const emit = defineEmits([
  'setting',
  'search',
  'create',
  'reset',
  'update:keyword',
  'change',
  'clear',
  'confirm',
]);
watch(
  searchText,
  () => {
    if (searchText.value.length === 0) {
      emit('clear');
      return;
    }
    emit('update:keyword', searchText.value);
  },
  {
    deep: true,
  },
);
</script>

<style lang="scss" scoped></style>
