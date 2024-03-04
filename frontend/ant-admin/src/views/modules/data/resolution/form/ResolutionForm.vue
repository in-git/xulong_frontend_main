<template>
  <div class="system-form">
    <div class="flex justify-between">
      <h1 class="text-bold text-24">
        Edit
        <a-tag class="text-16">{{ resolutionForm.description }}</a-tag>
      </h1>
      <div v-if="resolutionForm.resolutionId">
        <a-button type="link" @click="preview = !preview">
          Preview
          <EyeFilled v-if="!preview" />
          <EyeInvisibleOutlined v-else />
        </a-button>
      </div>
    </div>
    <a-divider></a-divider>
    <!--  -->
    <div class="preview my-12" v-if="preview">
      <PreviewVue :width="resolutionForm.width" :height="resolutionForm.height"></PreviewVue>
    </div>

    <!--  -->
    <div class="form-title">Resolution Info</div>

    <a-form :model="resolutionForm">
      <a-card>
        <a-form-item label="Width">
          <div class="flex justify-right">
            <a-input-number
              style="width: 200px"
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
              style="width: 200px"
              :min="50"
              :max="2000"
              v-model:value="resolutionForm.height"
            ></a-input-number>
          </div>
        </a-form-item>
        <a-divider />
        <a-form-item label="Description">
          <div class="flex justify-right">
            <a-input style="width: 200px" v-model:value="resolutionForm.description"></a-input>
          </div>
        </a-form-item>
        <a-divider />
        <a-form-item label="Scale">
          <div class="flex justify-right">
            <a-input-number
              :step="0.1"
              style="width: 200px"
              v-model:value="resolutionForm.scale"
            ></a-input-number>
          </div>
        </a-form-item>
      </a-card>
      <!--  -->
      <div class="form-title">
        <a-button type="link" @click="more = !more">
          More
          <CaretRightOutlined v-if="!more" />
          <CaretDownOutlined v-else />
        </a-button>
      </div>
      <a-card v-if="more">
        <DeviceColorPicker v-model="resolutionForm.color"></DeviceColorPicker>
      </a-card>
      <a-divider></a-divider>
      <div class="form-save text-center">
        <a-button type="primary" size="middle">
          Save
          <template #icon>
            <SaveOutlined />
          </template>
        </a-button>
      </div>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import DeviceColorPicker from '@/views/components/device-color-picker/DeviceColorPicker.vue';
import {
  CaretDownOutlined,
  CaretRightOutlined,
  EyeFilled,
  EyeInvisibleOutlined,
} from '@ant-design/icons-vue';
import PreviewVue from './Preview.vue';
import { resolutionForm } from './data';
const preview = ref(false);
const more = ref(false);
</script>

<style lang="scss" scoped>
::v-deep(.ant-form-item) {
  margin-bottom: 0;
}

::v-deep(.ant-divider) {
  margin: 12px 0;
}
.form-title {
  margin: 12px 0;
  font-size: 18px;
  color: #113;
}
.save {
  position: sticky;
  bottom: 0;
  padding: 24px;
}
</style>
