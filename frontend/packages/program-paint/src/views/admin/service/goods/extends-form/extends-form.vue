<template>
  <div class="filed-list px-16">
    <a-scrollbar style="height: 100%; overflow: auto">
      <a-form size="mini" :model="form" auto-label-width layout="vertical">
        <a-form-item
          v-for="(item, key) in form.expands"
          :key="key"
          field="goodsName"
          :rules="{ message: tc['校验失败'] }"
          :label="item.fieldName"
        >
          <a-textarea
            v-model="item.value"
            allow-clear
            :max-length="250"
            show-word-limit
          />
        </a-form-item>
      </a-form>
    </a-scrollbar>
  </div>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';
  import { form } from '../form';

  const tc = translate('公共模块');
</script>

<style lang="scss" scoped></style>
