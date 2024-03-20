<template>
  <a-card class="mb-12">
    <h4 class="text-bold text-16 mb-12">{{ title }}</h4>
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

          <a-button @click="emit('reload')">
            <ReloadOutlined />
          </a-button>
          <a-button @click="reset" danger>Reset</a-button>
        </div>
      </slot>

      <div class="flex gc-8">
        <slot></slot>
      </div>
    </a-flex>
  </a-card>
</template>

<script setup lang="ts">
import { PlusOutlined } from '@ant-design/icons-vue';

const searchText = ref<string>('');
const props = withDefaults(
  defineProps<{
    placeholder?: string;
    keyword?: string | number;
    title: string;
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
  'reload',
]);

const reset = () => {
  searchText.value = '';
  emit('update:keyword', '');
  emit('reset');
};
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
