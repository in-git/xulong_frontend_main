<template>
  <div>
    <a-page-header class="pt-0" @back="back" title="编辑信息"></a-page-header>

    <a-spin :spinning="table.loading" class="w-[100%]">
      <a-form layout="vertical" @finish="submit" :rules="formRules" :model="form" ref="formRef">
        <a-row :gutter="12">
          <a-col :span="12">
            <a-card>
              <a-form-item label="主题名称">
                <a-input allow-clear class="w-fit" v-model:value="form.themeName" />
              </a-form-item>
              <a-form-item label="选择尺寸" v-if="!form.themeId">
                <a-radio-group v-model:value="size">
                  <a-radio
                    v-for="item in eslResolutionOptions"
                    @click="setWH(item)"
                    :value="item.value"
                  >
                    {{ item?.label }}
                  </a-radio>
                </a-radio-group>
              </a-form-item>
              <a-form-item label="宽度" name="width">
                <a-input-number allow-clear disabled class="w-fit" v-model:value="form.width" />
              </a-form-item>
              <a-form-item label="高度" name="height">
                <a-input-number allow-clear disabled class="w-fit" v-model:value="form.height" />
              </a-form-item>
              <a-form-item label="是否共享">
                <a-radio-group :options="isOptions" v-model:value="form.share"></a-radio-group>
              </a-form-item>
              <a-form-item label="主题分类">
                <a-radio-group
                  :options="themeTypeOptions"
                  v-model:value="form.category"
                ></a-radio-group>
              </a-form-item>
              <div class="flex gap-4">
                <a-button type="primary" htmlType="submit">保存</a-button>
                <a-button @click="reset">重置</a-button>
              </div>
            </a-card>
          </a-col>
          <a-col :span="12">
            <a-card>
              <a-form-item label="主题背景">
                <div class="flex gap-4">
                  <XImage :src="form.background" :height="300" style="object-fit: contain"></XImage>
                  <div class="border w-[200px] flex justify-center items-center cursor-pointer">
                    <span class="text-[2rem] text-gray-500">
                      <plus-outlined />
                    </span>
                  </div>
                  <button
                    type="button"
                    class="border create w-[200px] flex justify-center items-center"
                  >
                    <span class="text-[2rem]">绘制</span>
                  </button>
                </div>
              </a-form-item>
            </a-card>
          </a-col>
        </a-row>
      </a-form>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import type { IResponse } from '@/api/config/types';
import { list } from '../data/curd';
import { allowEditMenu, table } from '../data/data';
import { formRef, form, formRules } from '../data/form';
import { themeTypeOptions, eslResolutionOptions } from '../data/options';
import type { IResolution } from '@/api/modules/data/resolution';
import { isOptions } from '@/data/system.options';
import { updateTheme } from '@/api/modules/lcd/theme';
import { notify } from '@/utils/common/common';

const size = ref();
const back = () => {
  allowEditMenu.value = false;
  reset();
};

const setWH = (e: IResolution) => {
  console.log(e);
  form.value.width = e.width;
  form.value.height = e.height;
};
const submit = async () => {
  table.value.loading = true;
  let result: IResponse | undefined = undefined;
  if (!form.value.themeId) {
  } else {
    const { data } = await updateTheme(form.value);
    result = data;
  }
  notify(result);
  table.value.loading = false;
  await list();
  back();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped>
.create {
  background-image: linear-gradient(to top, #fbc2eb 0%, #a6c1ee 100%);
  background-blend-mode: difference;
  border-radius: var(--radius);
}
</style>
