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
        :disabled="isAdmin()"
      >
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-form-item :label="t('价签编码')">
            <a-input allow-clear v-model:value="form.tagCode" />
          </a-form-item>

          <a-form-item :label="t('区域')">
            <a-input allow-clear v-model:value="form.location" />
          </a-form-item>

          <a-form-item :label="t('尺寸')" :wrapper-col="{ span: 18 }">
            <esl-resolutions disabled v-model="form.resolutionId" />
          </a-form-item>
          <a-form-item :label="t('颜色')">
            <device-color-options disabled v-model="form.tagColor" />
          </a-form-item>
          <a-form-item :label="t('基站')" :wrapper-col="{ span: 18 }">
            <StationOptions disabled v-model="form.stationId" />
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
import { isAdmin } from '@/utils/auth/perm';
import { updatePriceTag } from '@/api/modules/esl/priceTag';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  table.value.loading = true;
  let result: IResponse | undefined = undefined;
  if (form.value.tagId) {
    const { data } = await updatePriceTag(form.value);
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
