<template>
  <div class="flex gap-4">
    <UploadGroup v-bind="createConfig"></UploadGroup>
    <UploadGroup v-bind="updateConfig"></UploadGroup>
    <UploadGroup v-bind="migrationConfig"></UploadGroup>
  </div>
</template>

<script setup lang="ts">
import { type UploadGroupParams } from '@/api/modules/utils/files';

import allocation from './allocation.vue';

interface Result {
  sum: number;
  suc: number;
  exists: number;
  unknown: number;
  tips: any[];
}
const createConfig: UploadGroupParams = {
  uploadType: '',
  downloadType: '0',
  downloadLink: `/priceTag/priceTag/warehouse/xlsx`,
  uploadLink: `/priceTag/priceTag/warehouse/xlsx`,
  uploadText: '标签批量新增',
  showResult: true,
};
const updateConfig: UploadGroupParams = {
  uploadType: '',
  downloadType: '',
  downloadLink: `/priceTag/priceTag/xlsx`,
  uploadLink: `/priceTag/priceTag/xlsx`,
  uploadText: '标签批量绑定',
  showResult: false,
};

const migrationConfig: UploadGroupParams = {
  uploadType: '0',
  downloadType: '',
  downloadLink: `/priceTag/priceTag/shift/xlsx`,
  uploadLink: `/priceTag/priceTag/shift/xlsx`,
  uploadText: '批量迁移',
  showResult: true,
};
</script>

<style lang="scss" scoped></style>
