<template>
  <div>
    <a-page-header class="pt-0" @back="back" :title="t('填写表单')"></a-page-header>
    <a-spin :spinning="table.loading" class="w-[100%]">
      <a-form
        layout="vertical"
        @finish="submit"
        :rules="formRules"
        :model="form"
        ::label-col="{ span: 4 }"
        :wrapper-col="{ span: 12 }"
        ref="formRef"
      >
        <a-form-item>
          <a-card>
            <a-descriptions title="价签详情">
              <a-descriptions-item label="MAC">
                {{ form.mac }}
              </a-descriptions-item>
              <a-descriptions-item :label="t('固件版本')">
                {{ form.fwVersion }}
              </a-descriptions-item>
              <a-descriptions-item :label="t('尺寸信息')">
                {{ form.resolutionDesc }}
              </a-descriptions-item>
              <a-descriptions-item :label="t('刷新次数')">
                {{ form.refreshTimes }}
              </a-descriptions-item>
              <a-descriptions-item :label="t('商品名称')">
                {{ form.goodsName }}
              </a-descriptions-item>
              <a-descriptions-item :label="t('最后更新时间')">
                {{ form.lastUpdateTime }}
              </a-descriptions-item>
            </a-descriptions>
          </a-card>
        </a-form-item>

        <a-card :bordered="false">
          <a-form-item :label="t('设备ID')" name="mediaId">
            <a-input allow-clear v-model:value="form.mediaId" />
          </a-form-item>
          <a-form-item :label="t('区域')" name="location">
            <a-input allow-clear v-model:value="form.location" />
          </a-form-item>
          <a-form-item :label="t('尺寸')" name="mac">
            <LibrarySizeOptions
              v-model:model-value="form.resolutionId"
              disabled
            ></LibrarySizeOptions>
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
import { updateMedia, createMedia } from '@/api/modules/lcd/lcd-device';
import { notify } from '@/utils/common/common';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  table.value.loading = true;
  let result: IResponse | undefined = undefined;
  if (!form.value.mediaId) {
    const { data } = await createMedia(form.value);
    result = data;
    /* 添加 */
  } else {
    const { data } = await updateMedia(form.value);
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

<style lang="scss" scoped>
:deep(.ant-card) {
  box-shadow: none;
}
</style>
