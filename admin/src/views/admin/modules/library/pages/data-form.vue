<template>
  <div>
    <a-page-header class="pt-0" @back="back" title="编辑信息"></a-page-header>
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
          <a-form-item label="上传文件">
            <Uploader :accept="accept()" />
          </a-form-item>

          <div class="flex gap-4">
            <a-button type="primary" htmlType="submit">保存</a-button>
            <a-button @click="reset">重置</a-button>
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

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const accept = () => {
  const mime: any = {
    '0': 'image/*',
    '1': 'video/mp4,video/avi',
    '2': '.ttf, .otf, .woff, .woff2',
  };
  return mime[form.value.type];
};

const submit = () => {
  let result: IResponse | undefined = undefined;
  if (!form.value.resId) {
    /* 添加 */
  } else {
    /* 修改 */
  }
  reset();
  list();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped>
:deep(.ant-card) {
  box-shadow: none !important;
}
</style>
