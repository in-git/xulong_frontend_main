<template>
  <div>
    <a-page-header class="pt-0" @back="back" :title="t('填写表单')"></a-page-header>
    <a-spin :spinning="table.loading" class="w-[100%]">
      <a-form
        layout="vertical"
        @finish="submit"
        :rules="formRules"
        :model="form"
        ref="formRef"
        ::label-col="{ span: 4 }"
        :wrapper-col="{ span: 8 }"
      >
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-form-item :label="t('宽度')" name="width">
            <a-input allow-clear v-model:value="form.width" />
          </a-form-item>
          <a-form-item :label="t('高度')" name="height">
            <a-input allow-clear v-model:value="form.width" />
          </a-form-item>
          <a-form-item :label="t('缩放')" name="scale">
            <a-input-number allow-clear v-model:value="form.scale" />
          </a-form-item>
          <a-form-item :label="t('模式')" name="mode">
            <a-input allow-clear v-model:value="form.mode" />
          </a-form-item>
          <a-form-item :label="t('旋转')" name="toRotate">
            <a-input allow-clear v-model:value="form.toRotate" />
          </a-form-item>
          <a-form-item :label="t('颜色')" name="color">
            <a-input allow-clear v-model:value="form.color" />
          </a-form-item>
          <a-form-item ::label="t('描述')" name="description">
            <a-textarea allow-clear v-model:value="form.description" />
          </a-form-item>

          <div class="flex gap-4">
            <a-button type="primary" htmlType="submit">{{ t('保存') }}</a-button>
            <a-button @click="reset">{{ t('重置') }}</a-button>
          </div>
        </a-card>
      </a-form>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import type { IResponse } from '@/api/config/types';
import { list } from '../data/curd';
import { allowEditMenu, table } from '../data/data';
import { formRef, form, formRules } from '../data/form';
const { t } = useI18n();
const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  table.value.loading = true;
  let result: IResponse | undefined = undefined;
  if (!form.value.resolutionId) {
    /* 添加 */
  } else {
    /* 修改 */
  }

  await list();
  back();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped></style>
