<template>
  <div>
    <a-form
      class="w-[60%] mx-auto"
      :label-col="{
        span: 9,
      }"
      :model="form"
      v-if="form"
      ref="formRef"
    >
      <a-form-item :label="t('Data source')">
        <a-select
          :placeholder="t('Please select data source')"
          :options="translateOptions(connectionType, t)"
          v-model:value="type"
          allow-clear
          @change="setOption"
        ></a-select>
      </a-form-item>

      <a-form-item
        :label="t('Cashier platform')"
        required
        name="cashierPlatform"
        v-if="[dataSourceItems.SQL, dataSourceItems.API].includes(type)"
      >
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
        <a-select v-model:value="form.electronicScaleBrand" :options="electronicOptions"></a-select>
      </a-form-item>
    </a-form>

    <a-divider></a-divider>
    <div class="text-center">
      <a-button @click="nextStep" :disabled="!type">{{ t('Next step') }}</a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { apiConfig, fetchOptions } from '@/api/modules';
import { translateOptions } from '@/utils/common/format';
import type { FormInstance } from 'ant-design-vue';
import type { LabelValueType } from 'ant-design-vue/es/vc-tree-select/interface';
import { connectionType } from '../options';
import type { ConnectionType, DataConnectionForm } from '../types';
import { dataSourceItems } from './data';

const { t } = useI18n();
const formRef = ref<FormInstance>();
const cashierPlatformList = ref<LabelValueType[]>([]);
const electronicOptions = ref<LabelValueType[]>([]);
const type = ref<ConnectionType>('');
const form = defineModel<DataConnectionForm>('form');
const step = defineModel<number>('step');

const nextStep = async () => {
  try {
    await formRef.value?.validate();
    await fetchDataSource();
    if (form.value) {
      form.value.type = type.value;

      if (type.value === dataSourceItems.ElectronicScale) {
        step.value = 3;
      } else {
        step.value = 2;
      }
    }
  } catch (error) {}
};

const setOption = async (value: any) => {
  let map: Record<string, string> = {
    [dataSourceItems.SQL]: 'database',
    [dataSourceItems.API]: 'api',
    [dataSourceItems.ElectronicScale]: 'scale',
  };
  if ([dataSourceItems.SQL, dataSourceItems.API].includes(value)) {
    const { data } = await fetchOptions(map[value]);
    cashierPlatformList.value = data.data.map(v => {
      if (v.children && v.children.length > 0) {
        v.selectable = false;
      }
      return v;
    });
  } else if (value === dataSourceItems.ElectronicScale) {
    const { data } = await fetchOptions('scale');
    electronicOptions.value = data.data;
  }
};
const fetchDataSource = async () => {
  if (!form.value) return;
  if ([dataSourceItems.SQL, dataSourceItems.API].includes(type.value)) {
    const { data } = await apiConfig(form.value.cashierPlatform);
    form.value.sql = data.data.data;
    console.log(data.data);
  }
};
</script>

<style lang="scss" scoped></style>
