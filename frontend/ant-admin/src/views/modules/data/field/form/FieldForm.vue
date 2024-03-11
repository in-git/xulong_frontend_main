<template>
  <div class="system-form">
    <a-card class="mb-12">
      <h1 class="text-bold text-24">
        Edit
        <a-tag class="text-16">{{ fieldForm.fieldName }}</a-tag>
      </h1>
    </a-card>
    <a-form
      :model="fieldForm"
      @finish="finish"
      :label-col="{
        span: 4,
      }"
      :wrapper-col="{
        span: 8,
        offset: 1,
      }"
    >
      <a-space direction="vertical" :size="16" class="w-100">
        <a-card>
          <a-form-item label="Field name" name="fieldName">
            <a-input
              class="w-100"
              placeholder="Please input field name"
              v-model:value="fieldForm.fieldName"
            ></a-input>
          </a-form-item>

          <a-form-item label="Status" name="status">
            <div class="flex justify-right">
              <a-radio-group v-model:value="fieldForm.status" button-style="solid">
                <a-radio-button v-for="item in statusOptions" :key="item.value" :value="item.value">
                  {{ item.label }}
                </a-radio-button>
              </a-radio-group>
            </div>
          </a-form-item>

          <a-form-item label="Field type" name="fieldType">
            <div class="flex justify-right">
              <a-radio-group v-model:value="fieldForm.fieldType" button-style="solid">
                <a-radio-button v-for="item in filedOptions" :key="item.value" :value="item.value">
                  {{ item.label }}
                </a-radio-button>
              </a-radio-group>
            </div>
          </a-form-item>

          <a-row>
            <a-col :span="8" :offset="5">
              <div class="text-right">
                <FormSave :mode="fieldForm.fieldId"></FormSave>
              </div>
            </a-col>
          </a-row>
        </a-card>
      </a-space>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { createField, updateField } from '@/api/modules/data/field/field';
import { closeWin } from '@/data/config/window';
import { filedOptions } from '@/data/options/management';
import FormSave from '@/views/components/form-save/FormSave.vue';
import { message } from 'ant-design-vue';
import { loadFieldData } from '../table/data';
import { fieldForm, statusOptions } from './data';

const finish = async () => {
  if (!fieldForm.value.fieldId) {
    const { data } = await createField(fieldForm.value);
    message.success(data.msg);
  } else {
    const { data } = await updateField(fieldForm.value);
    message.success(data.msg);
  }
  loadFieldData();
  closeWin('field');
};
</script>

<style lang="scss" scoped></style>
