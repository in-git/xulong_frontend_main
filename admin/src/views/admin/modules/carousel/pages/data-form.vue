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
        :label-col="{ span: 4 }"
        :wrapper-col="{ span: 8 }"
      >
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-form-item label="图片">
            <Uploader />
          </a-form-item>
          <a-form-item label="开启">
            <LocalOptions :option="SYSTEM_OPTION_TYPE.IS" v-model="form.enable"></LocalOptions>
          </a-form-item>
          <a-form-item label="链接">
            <a-input v-model:value="form.link" />
          </a-form-item>
          <a-form-item label="排序">
            <a-input-number v-model:value="form.sort" />
          </a-form-item>
          <a-form-item label="排序">
            <a-time-range-picker />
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
import { addCarousel, updateCarousel } from '@/api/modules/data/carousel';
import { SYSTEM_OPTION_TYPE } from '@/enum/system';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  table.value.loading = true;
  let result: IResponse | undefined = undefined;
  if (!form.value.id) {
    const { data } = await addCarousel(form.value);
    result = data;
    /* 添加 */
  } else {
    /* 修改 */
    const { data } = await updateCarousel(form.value);
    result = data;
  }
  await list();
  back();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped></style>
