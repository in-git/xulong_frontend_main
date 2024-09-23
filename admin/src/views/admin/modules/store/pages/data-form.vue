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
          <a-form-item :label="t('门店名称')" name="storeName">
            <a-input allow-clear v-model:value="form.storeName" />
          </a-form-item>

          <a-form-item :label="t('门店管理者')" name="storeManager">
            <a-input allow-clear v-model:value="form.storeManager" />
          </a-form-item>

          <a-form-item :label="t('联系电话')" name="telephone">
            <a-input allow-clear v-model:value="form.telephone" />
          </a-form-item>

          <a-form-item :label="t('账号')" name="storeNo">
            <a-input allow-clear v-model:value="form.storeName" />
          </a-form-item>
          <a-form-item :label="t('密码')" name="password">
            <a-input-password allow-clear />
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
import { addStore, updateStore } from '@/api/modules/auth/store';
import { notify } from '@/utils/common/common';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  table.value.loading = true;
  let result: IResponse | undefined = undefined;
  if (!form.value.id) {
    const { data } = await addStore(form.value);
    result = data;
    /* 添加 */
  } else {
    const { data } = await updateStore(form.value);
    result = data;
    /* 修改 */
  }
  table.value.loading = true;
  notify(result);
  await list();
  back();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped></style>
