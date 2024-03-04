<template>
  <div class="system-form">
    <a-card class="mb-12">
      <h1 class="text-bold text-24">
        Edit
        <a-tag class="text-16">{{ fieldForm.fieldName }}</a-tag>
      </h1>
    </a-card>
    <a-form :model="fieldForm" @finish="finish">
      <a-space direction="vertical" :size="16" class="w-100">
        <a-card>
          <a-form-item label="Field name" name="fieldName">
            <div class="flex justify-right">
              <a-input
                style="width: 200px"
                placeholder="Please input field name"
                v-model:value="fieldForm.fieldName"
              ></a-input>
            </div>
          </a-form-item>
        </a-card>
        <a-card>
          <a-form-item label="Status" name="status">
            <div class="flex justify-right">
              <a-radio-group
                v-model:value="fieldForm.status"
                button-style="solid"
                style="width: 200px"
              >
                <a-radio-button v-for="item in statusOptions" :key="item.value" :value="item.value">
                  {{ item.label }}
                </a-radio-button>
              </a-radio-group>
            </div>
          </a-form-item>
        </a-card>

        <a-card>
          <a-form-item label="Field type" name="fieldType">
            <div class="flex justify-right">
              <a-radio-group
                v-model:value="fieldForm.fieldType"
                button-style="solid"
                style="width: 200px"
              >
                <a-radio-button v-for="item in filedOptions" :key="item.value" :value="item.value">
                  {{ item.label }}
                </a-radio-button>
              </a-radio-group>
            </div>
          </a-form-item>
        </a-card>
        <div class="text-center form-save">
          <a-button type="primary" htmlType="submit" size="middle">
            <template v-if="!fieldForm.fieldId">Save</template>
            <template v-else>Update</template>
          </a-button>
        </div>
      </a-space>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { createField, updateField } from '@/api/modules/data/field/field';
import { closeWin } from '@/data/config/window';
import { filedOptions } from '@/data/options/management';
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

<style lang="scss" scoped>
::v-deep(.ant-form-item) {
  margin-bottom: 0;
}
</style>
@/api/modules/data/field/field
