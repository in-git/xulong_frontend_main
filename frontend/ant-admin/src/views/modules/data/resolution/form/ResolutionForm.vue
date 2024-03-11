<template>
  <div class="system-form">
    <a-form
      :model="resolutionForm"
      :label-col="{
        span: 6,
      }"
      :wrapper-col="{
        offset: 4,
        span: 14,
      }"
    >
      <a-card class="mb-8">
        <div class="flex justify-between">
          <h1 class="text-bold text-24">
            Edit
            <a-tag class="text-16">{{ resolutionForm.description }}</a-tag>
          </h1>
          <div class="form-save text-center">
            <a-button type="primary" size="middle">
              Save
              <template #icon>
                <SaveOutlined />
              </template>
            </a-button>
          </div>
        </div>
      </a-card>

      <a-row :gutter="8">
        <a-col :span="12">
          <a-card
            title="Resolution Info"
            :body-style="{
              height: '430px',
            }"
          >
            <a-form-item label="Width">
              <div class="flex justify-right">
                <a-input-number
                  class="w-100"
                  :min="50"
                  :max="2000"
                  v-model:value="resolutionForm.width"
                ></a-input-number>
              </div>
            </a-form-item>
            <a-divider />
            <a-form-item label="Height">
              <div class="flex justify-right">
                <a-input-number
                  class="w-100"
                  :min="50"
                  :max="2000"
                  v-model:value="resolutionForm.height"
                ></a-input-number>
              </div>
            </a-form-item>
            <a-divider />
            <a-form-item label="Description">
              <div class="flex justify-right">
                <a-input class="w-100" v-model:value="resolutionForm.description"></a-input>
              </div>
            </a-form-item>
            <a-divider />
            <a-form-item label="Scale">
              <div>
                <a-input-number
                  :step="0.1"
                  class="w-100"
                  v-model:value="resolutionForm.scale"
                ></a-input-number>

                <div class="text-12 text-999">
                  The size of the scale when you first enter the template
                </div>
              </div>
            </a-form-item>
          </a-card>
        </a-col>
        <a-col :span="12">
          <a-card title="Select device color">
            <DeviceColorPicker v-model="resolutionForm.color"></DeviceColorPicker>
          </a-card>
          <a-card class="mt-8" title="Select screen">
            <ScreenSelector />
          </a-card>
        </a-col>
      </a-row>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import DeviceColorPicker from '@/views/components/device-color-picker/DeviceColorPicker.vue';

import ScreenSelector from '@/views/components/screen-selector/ScreenSelector.vue';
import { resolutionForm } from './data';
</script>

<style lang="scss" scoped>
::v-deep(.ant-divider) {
  margin: 12px 0;
}
.save {
  position: sticky;
  bottom: 0;
  padding: 24px;
}
</style>
