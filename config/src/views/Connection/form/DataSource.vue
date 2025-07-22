<template>
  <div>
    <a-form
      class="w-[60%] mx-auto"
      :label-col="{
        span: 9,
      }"
      v-if="form"
    >
      <a-form-item :label="t('Data source')">
        <a-select
          :placeholder="t('Please select data source')"
          :options="translateOptions(connectionType, t)"
          v-model:value="type"
          allow-clear
        ></a-select>
      </a-form-item>

      <a-form-item :label="t('Cashier platform')" v-if="[dataSourceItems.SQL].includes(type)">
        <a-tree-select
          :tree-data="cashierPlatformList"
          v-model:value="form.cashierPlatform"
          allow-clear
        ></a-tree-select>
      </a-form-item>

      <a-form-item
        :label="t('Electronic scale brand')"
        v-else-if="type === dataSourceItems.ElectronicScale"
      >
        <a-select v-model:value="form.electronicScaleBrand"></a-select>
      </a-form-item>

      <a-form-item v-if="type === dataSourceItems.API" :label="t('Cashier platform')">
        <a-select v-model:value="form.cashierPlatform"></a-select>
      </a-form-item>
    </a-form>

    <a-divider></a-divider>
    <div class="text-center">
      <a-button @click="nextStep" :disabled="!type">{{ t('Next step') }}</a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { translateOptions } from '@/utils/common/format';
import { cashierPlatformList, connectionType } from '../options';
import type { ConnectionType, DataConnectionForm } from '../types';
import { dataSourceItems } from './data';

const { t } = useI18n();
const type = ref<ConnectionType>('');
const form = defineModel<DataConnectionForm>('form');
const step = defineModel<number>('step');

const nextStep = () => {
  if (form.value) {
    form.value.type = type.value;
    if (type.value === dataSourceItems.ElectronicScale) {
      step.value = 3;
    } else {
      step.value = 2;
    }
  }
};
</script>

<style lang="scss" scoped></style>
