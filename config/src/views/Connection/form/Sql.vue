<template>
  <div>
    <a-form
      class="w-[70%] mx-auto"
      :label-col="{
        span: 8,
      }"
      v-if="form"
      :model="form.sql"
      :rules="rules"
      ref="formRef"
    >
      <a-form-item :label="t('Data connection')">
        <a-radio-group>
          <a-radio checked>{{ t('Incremental connection') }}</a-radio>
        </a-radio-group>
      </a-form-item>

      <a-form-item :label="t('Data source type')" name="type">
        <a-select v-model:value="form.sql.type" :options="sqlType" allowClear></a-select>
      </a-form-item>

      <a-form-item :label="t('Data source IP')" name="ip">
        <a-input v-model:value="form.sql.ip" allowClear></a-input>
      </a-form-item>

      <a-form-item :label="t('Data source port')" name="port">
        <a-input v-model:value="form.sql.port" allowClear></a-input>
      </a-form-item>

      <a-form-item :label="t('Data source username')" name="account">
        <a-input v-model:value="form.sql.account" allowClear></a-input>
      </a-form-item>

      <a-form-item :label="t('Data source password')" name="password">
        <a-input v-model:value="form.sql.password" allowClear></a-input>
      </a-form-item>

      <a-form-item :label="t('Data source query SQL')" name="sqlStatement">
        <a-input v-model:value="form.sql.sqlStatement" allowClear></a-input>
      </a-form-item>
    </a-form>
    <a-divider></a-divider>
    <div class="text-center">
      <a-button-group>
        <a-button @click="prevStep">{{ t('Previous step') }}</a-button>
        <a-button @click="nextStep">{{ t('Next step') }}</a-button>
      </a-button-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { FormInstance, Rule } from 'ant-design-vue/es/form';
import { sqlType } from '../options';
import type { DataConnectionForm } from '../types';

const step = defineModel<number>('step');
const form = defineModel<DataConnectionForm>('form');
const formRef = ref<FormInstance>();
const { t } = useI18n();

const rules: Partial<Record<keyof DataConnectionForm['sql'], Rule[]>> = {
  ip: [{ required: true, message: t('Please input Data source ip') }],
  port: [{ required: true, message: t('Please input Data source port') }],
  account: [{ required: true, message: t('Please input Data source username') }],
  password: [{ required: true, message: t('Please input Data source password') }],
  name: [{ required: true, message: t('Please input Data source name') }],
  type: [{ required: true, message: t('Please input Data source type') }],
};

const nextStep = async () => {
  try {
    await formRef.value?.validate();
    step.value!++;
  } catch (error) {}
};

const prevStep = () => {
  step.value!--;
};
</script>

<style lang="scss" scoped></style>
