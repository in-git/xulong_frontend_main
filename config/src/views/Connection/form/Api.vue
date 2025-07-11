<template>
  <div>
    <a-form
      class="w-[60%] mx-auto"
      :label-col="{
        span: 6,
      }"
      :rules="rules"
      ref="formRef"
      v-if="form"
      :model="form.api"
    >
      <a-form-item :label="t('Data Connection')">
        <a-radio-group>
          <a-radio checked>{{ t('Incremental connection') }}</a-radio>
        </a-radio-group>
      </a-form-item>

      <a-form-item :label="t('Developer Key')" name="developerKey">
        <a-input
          :placeholder="t('Please enter developer key')"
          v-model:value="form.api.developerKey"
        />
      </a-form-item>

      <a-form-item :label="t('Secret Key')" name="secretKey">
        <a-input
          allow-clear
          :placeholder="t('Please enter secret key')"
          v-model:value="form.api.secretKey"
        />
      </a-form-item>

      <a-form-item :label="t('Merchant ID')" name="merchantID">
        <a-input
          allow-clear
          :placeholder="t('Please enter merchant id')"
          v-model:value="form.api.merchantID"
        />
      </a-form-item>

      <a-form-item :label="t('Store Code GID')" name="storeCodeGID">
        <a-input
          allow-clear
          :placeholder="t('Please enter store code gid')"
          v-model:value="form.api.storeCodeGID"
        />
      </a-form-item>
    </a-form>

    <a-col :span="24">
      <a-divider></a-divider>
      <div class="text-center">
        <a-button-group>
          <a-button @click="prevStep">{{ t('Previous step') }}</a-button>
          <a-button @click="nextStep">{{ t('Next step') }}</a-button>
        </a-button-group>
      </div>
    </a-col>
  </div>
</template>

<script setup lang="ts">
import type { FormInstance, Rule } from 'ant-design-vue/es/form';
import type { DataConnectionForm } from '../types';

const { t } = useI18n();
const step = defineModel<number>('step');
const form = defineModel<DataConnectionForm>('form');
const formRef = ref<FormInstance>();

const rules: Partial<Record<keyof DataConnectionForm['api'], Rule[]>> = {
  developerKey: [{ required: true, message: t('Please enter developer key') }],
  secretKey: [{ required: true, message: t('Please enter secret key') }],
  merchantID: [{ required: true, message: t('Please enter merchant id') }],
  storeCodeGID: [{ required: true, message: t('Please enter store code gid') }],
};

const prevStep = () => {
  step.value!--;
};

const nextStep = async () => {
  try {
    await formRef.value?.validate();
    step.value!++;
  } catch (error) {}
};
</script>

<style lang="scss" scoped></style>
