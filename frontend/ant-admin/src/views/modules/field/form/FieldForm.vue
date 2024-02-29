<template>
  <div class="field-form p-12">
    <a-card>
      <h1 class="text-bold text-24">
        Edit
        <a-tag class="text-16">{{ fieldForm.fieldName }}</a-tag>
      </h1>
    </a-card>
    <a-form :model="fieldForm" layout="vertical" @finish="finish">
      <a-space direction="vertical" class="w-100">
        <a-card>
          <a-form-item label="Field name" name="fieldName">
            <a-input
              style="width: 200px"
              placeholder="Please input field name"
              v-model:value="fieldForm.fieldName"
            ></a-input>
          </a-form-item>
        </a-card>
        <a-card>
          <a-form-item label="Status" name="status">
            <a-segmented v-model:value="fieldForm.status" :options="statusOptions">
              <template #label="{ payload, value: val }">
                <div class="px-16 py-8">
                  <component
                    :is="payload.icon"
                    :style="{ color: payload.color }"
                    class="text-16"
                  ></component>
                  <div>{{ payload.title }}</div>
                </div>
              </template>
            </a-segmented>
          </a-form-item>
        </a-card>

        <a-card>
          <a-form-item label="Field type" name="fieldType">
            <a-radio-group
              v-model:value="fieldForm.fieldType"
              button-style="solid"
              :options="filedOptions"
            ></a-radio-group>
          </a-form-item>
        </a-card>
        <div class="text-center">
          <a-divider></a-divider>
          <a-button type="primary" htmlType="submit">
            <template v-if="!fieldForm.fieldId">Save</template>
            <template v-else>Update</template>
          </a-button>
        </div>
      </a-space>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { createField, updateField } from '@/api/modules/field/field';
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
  closeWin('fieldForm');
};
</script>

<style lang="scss" scoped>
.field-form {
  height: 100%;
  background: #f5f2f3;
  overflow-y: auto;
}
</style>
