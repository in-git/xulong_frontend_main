<template>
  <div class="system-form">
    <a-card class="mb-8">
      <h1 class="text-bold text-20">Edit Product</h1>
    </a-card>
    <a-card :body-style="{ minHeight: '500px' }">
      <a-form
        :label-col="{ span: 4 }"
        size="middle"
        :model="productFrom"
        @finish="submit"
        :wrapper-col="{
          span: 8,
        }"
      >
        <a-tabs @change="changeTab">
          <a-tab-pane key="base" tab="Base field">
            <!--  -->
            <a-form-item label="Barcode" required name="barCode">
              <a-input v-model:value="productFrom.barCode"></a-input>
            </a-form-item>
            <a-form-item label="Product name" required name="goodsName">
              <a-input v-model:value="productFrom.goodsName"></a-input>
            </a-form-item>
            <a-form-item label="Retail price" required name="retailPrice">
              <a-input-number v-model:vale="productFrom.retailPrice"></a-input-number>
            </a-form-item>
            <a-form-item label="Member price" required>
              <a-input-number></a-input-number>
            </a-form-item>
            <a-form-item label="Promotion price" required>
              <a-input-number></a-input-number>
            </a-form-item>
          </a-tab-pane>
          <!-- time -->
          <a-tab-pane key="time" tab="Time">
            <a-form-item label="Promotion begin">
              <a-date-picker
                class="w-100"
                v-model:value="productFrom.promotionBegin"
                :format="dateFormat"
              />
            </a-form-item>
            <a-form-item label="Promotion end">
              <a-date-picker
                class="w-100"
                v-model:value="productFrom.promotionEnd"
                formatType="YYYY-MM-DD"
              />
            </a-form-item>
            <a-form-item label="Shelf life">
              <a-date-picker
                class="w-100"
                v-model:value="productFrom.shelfLife"
                formatType="YYYY-MM-DD"
              />
            </a-form-item>
          </a-tab-pane>
          <!-- extra -->
          <a-tab-pane key="extra" tab="Extra field">
            <a-form-item label="Mode" required name="mode">
              <a-input v-model:value="productFrom.mode" :options="isOption"></a-input>
            </a-form-item>
            <a-form-item label="Share" required name="share">
              <a-radio-group v-model:value="productFrom.share" :options="isOption"></a-radio-group>
            </a-form-item>
          </a-tab-pane>
          <!-- addition -->
          <a-tab-pane key="addition" tab="Addition field">
            <a-card :loading="loading" class="mb-8">
              <template v-if="additionFields.length > 0">
                <a-row :gutter="12">
                  <a-col :span="8" v-for="item in additionFields" class="mb-12">
                    <a-input
                      v-model:value="item.value"
                      allow-clear
                      :placeholder="`Please enter ${item.fieldName}`"
                    >
                      <template #addonBefore>
                        <div class="filed-name">
                          {{ item.fieldName }}
                        </div>
                      </template>
                    </a-input>
                  </a-col>
                </a-row>
              </template>
              <a-form-item v-else label="Addition field">
                <a-empty></a-empty>
              </a-form-item>
            </a-card>
          </a-tab-pane>
        </a-tabs>
        <a-row>
          <a-col :span="20" :offset="4">
            <FormSave :mode="productFrom.goodsId" :loading="submitLoading" />
          </a-col>
        </a-row>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { getGoods, updateProduct } from '@/api/modules/data/product/product';
import type { ExpandsFields } from '@/api/modules/data/product/types';
import { closeWin } from '@/data/config/window';
import { isOption } from '@/data/options/system';
import FormSave from '@/views/components/form-save/FormSave.vue';
import { useDateFormat } from '@vueuse/core';
import { message } from 'ant-design-vue';
import type { Key } from 'ant-design-vue/es/_util/type';

import { productFrom } from './data';

const dateFormat = 'YYYY-MM-DD';
const loading = ref(false);
const submitLoading = ref(false);
const additionFields = ref<ExpandsFields[]>([]);
const changeTab = async (key: Key) => {
  if (key === 'addition') {
    loading.value = true;
    const { data } = await getGoods(productFrom.value.goodsId);
    loading.value = false;
    if (data.data) {
      additionFields.value = data.data.expands;
    }
  }
};

const submit = async () => {
  /* Update */
  if (productFrom.value.goodsId) {
    productFrom.value.expands = additionFields.value;
    submitLoading.value = true;
    // productFrom.value.promotionBegin = useDateFormat(
    //   productFrom.value.promotionBegin,
    //   'YYYY-MM-DD',
    // );
    console.log(useDateFormat(productFrom.value.promotionBegin, 'YYYY-MM-DD'));

    const { data } = await updateProduct(productFrom.value);
    message.success(data.msg);
    submitLoading.value = false;
    closeWin('product');
  }
};
</script>

<style lang="scss" scoped>
::v-deep(.ant-input) {
  width: 100%;
}
::v-deep(.ant-input-number) {
  width: 100%;
}
.filed-name {
  width: 100px;
  overflow: hidden;
}
</style>
