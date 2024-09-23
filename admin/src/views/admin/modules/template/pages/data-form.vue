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
          <a-form-item label="模版ID" name="templateId">
            <a-input allow-clear disabled v-model:value="form.templateId" />
          </a-form-item>
          <a-form-item label="模版名称" name="templateName">
            <a-input allow-clear v-model:value="form.templateName" />
          </a-form-item>
          <a-form-item label="是否共享" name="share">
            <LocalOptions
              :option="SYSTEM_OPTION_TYPE.IS"
              v-model:model-value="form.share"
            ></LocalOptions>
          </a-form-item>
          <a-form-item label="尺寸" name="resolutionId">
            <esl-resolutions v-model="form.resolutionId" disabled />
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
import { updateTemplate } from '@/api/modules/esl/template';
import type LocalOptions from '@/components/options/LocalOptions.vue';
import { SYSTEM_OPTION_TYPE } from '@/enum/system';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  table.value.loading = true;
  let result: IResponse | undefined = undefined;
  table.value.loading = true;

  if (form.value.templateId) {
    let { data } = await updateTemplate(form.value);
    result = data;
  }
  table.value.loading = false;
  await list();
  back();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped></style>
