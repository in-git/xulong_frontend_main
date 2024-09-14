<template>
  <div>
    <a-page-header class="pt-0" @back="back" title="编辑信息">
      <template #extra>
        <a-button type="primary" @click="submit">保存</a-button>
      </template>
    </a-page-header>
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
          <Step></Step>
          <template v-if="currentStep === 0">
            <Base></Base>
          </template>
          <template v-if="currentStep === 1">
            <SelectDevice></SelectDevice>
          </template>
          <template v-if="currentStep === 2">
            <TimeSelector></TimeSelector>
          </template>
        </a-card>
      </a-form>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import type { IResponse } from '@/api/config/types';
import { list } from '../data/curd';
import { allowEditMenu, table } from '../data/data';
import { formRef, resetForm, form, formRules } from '../data/form';
import Step from './advertisement/Step.vue';
import Base from './advertisement/Base.vue';
import SelectDevice from './advertisement/SelectDevice.vue';
import { currentStep } from './advertisement/data';
import TimeSelector from './advertisement/TimeSelector.vue';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  // table.value.loading = true;
  let result: IResponse | undefined = undefined;
  console.log(form.value);

  if (!form.value.id) {
    /* 添加 */
  } else {
    /* 修改 */
  }
  // await list();
  // back();
};
const reset = () => {
  resetForm();
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped>
:deep(.ant-card) {
  box-shadow: none;
}
</style>
