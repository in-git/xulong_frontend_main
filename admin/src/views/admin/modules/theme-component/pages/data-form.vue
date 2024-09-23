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
          <a-form-item :label="t('模板名称')">
            <a-input allow-clear v-model:value="form.templateName" />
          </a-form-item>
          <a-form-item :label="t('是否主模板')">
            <local-options :option="SYSTEM_OPTION_TYPE.MAJOR" v-model="form.major"></local-options>
          </a-form-item>
          <a-form-item :label="t('宽度')" name="width">
            <a-input disabled allow-clear v-model:value="form.width" />
          </a-form-item>
          <a-form-item :label="t('高度')" name="height">
            <a-input disabled allow-clear v-model:value="form.height" />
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
import { createThemeComponent } from '@/api/modules/lcd/theme.components';
import { updateThemeComponent } from '@/api/modules/lcd/theme.components';
import { notify } from '@/utils/common/common';
import { SYSTEM_OPTION_TYPE } from '@/enum/system';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  table.value.loading = true;
  let result: IResponse | undefined = undefined;
  if (!form.value.templateId) {
    const { data } = await createThemeComponent(form.value);
    result = data;
    /* 添加 */
  } else {
    const { data } = await updateThemeComponent(form.value);
    result = data;
  }
  notify(result);
  await list();
  back();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped></style>
