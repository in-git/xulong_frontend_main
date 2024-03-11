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
        :wrapper-col="{
          span: 8,
        }"
      >
        <a-tabs>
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
              <a-time-picker class="w-100" v-model:value="productFrom.promotionBegin" />
            </a-form-item>
            <a-form-item label="Promotion end">
              <a-time-picker class="w-100" v-model:value="productFrom.promotionEnd" />
            </a-form-item>
            <a-form-item label="Shelf life">
              <a-time-picker class="w-100" v-model:value="productFrom.shelfLife" />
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
            <a-form-item label="IIF">
              <a-input></a-input>
            </a-form-item>
          </a-tab-pane>
        </a-tabs>
        <a-row>
          <a-col :span="4"></a-col>
          <a-col :span="20">
            <FormSave :mode="productFrom.goodsId" />
          </a-col>
        </a-row>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { isOption } from '@/data/options/system';
import FormSave from '@/views/components/form-save/FormSave.vue';
import { productFrom } from './data';
</script>

<style lang="scss" scoped>
::v-deep(.ant-input) {
  width: 100%;
}
::v-deep(.ant-input-number) {
  width: 100%;
}
</style>
