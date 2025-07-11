<template>
  <div>
    <a-form
      class="w-[60%] mx-auto"
      :label-col="{
        span: 9,
      }"
      :model="form.store"
      v-if="form"
      :rules="rules"
      ref="formRef"
    >
      <a-form-item :label="t('Data connection')">
        <a-radio-group>
          <a-radio checked>{{ t('Incremental connection') }}</a-radio>
        </a-radio-group>
      </a-form-item>

      <a-form-item :label="t('Back-end address')" name="storeName">
        <a-input
          :placeholder="t('Please enter back-end address')"
          v-model:value="form.store.storeName"
          allow-clear
        ></a-input>
      </a-form-item>

      <a-form-item :label="t('Store account')" name="storeAccount">
        <a-input
          allow-clear
          :placeholder="t('Please enter store account')"
          v-model:value="form.store.storeAccount"
        ></a-input>
      </a-form-item>

      <a-form-item :label="t('Store password')" name="storePassword">
        <a-input
          :placeholder="t('Please enter store password')"
          allow-clear
          v-model:value="form.store.storePassword"
        ></a-input>
      </a-form-item>

      <a-divider></a-divider>
      <a-button-group>
        <a-button @click="onPrev">{{ t('Previous step') }}</a-button>
        <a-button @click="onNext">{{ t('Next step') }}</a-button>
      </a-button-group>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { message, type FormInstance } from 'ant-design-vue';
import type { Rule } from 'ant-design-vue/es/form';
import type { DataConnectionForm } from '../types';

const { t } = useI18n();

const step = defineModel<number>('step');
const form = defineModel<DataConnectionForm>('form');

const formRef = ref<FormInstance>();
const rules: Partial<Record<keyof DataConnectionForm['store'], Rule[]>> = {
  storeName: [{ required: true, message: t('Please enter back-end address') }],
  storeAccount: [{ required: true, message: t('Please enter store account') }],
  storePassword: [{ required: true, message: t('Please enter store password') }],
};

const onPrev = () => {
  step.value!--;
};

const onNext = async () => {
  try {
    await formRef.value?.validate();

    message.info('Configuration complete');
  } catch (error) {}
};
</script>

<style lang="scss" scoped></style>
