<template>
  <div class="create-painter flex flex-s">
    <div class="container">
      <!--  -->
      <div class="head core-head">
        <div class="flex align-center gc-4">
          <img :src="createPng" width="24" height="24" />
          新建模板
        </div>
        <div>
          <Icon @click="goBack" tips="Go back">
            <CloseOutlined />
          </Icon>
        </div>
      </div>

      <div class="flex h-100 flex-body">
        <ResolutionVue />
        <a-form :model="stageConfig" layout="horizontal" @finish="nextStep">
          <div class="sidebar px-8 flex flex-col justify-between pb-8 gr-4">
            <div class="mt-12 text-16">
              <img :src="configPng" width="24" />
              Template Config
            </div>

            <a-card>
              <a-form-item name="name" label="Template Name" required>
                <a-input
                  v-model:value="stageConfig.name"
                  placeholder="Please input template name!"
                  style="width: 200px"
                ></a-input>
              </a-form-item>
            </a-card>
            <a-card :bordered="false" title="Select Color">
              <DeviceColorPicker v-model="stageConfig.deviceColor"></DeviceColorPicker>
            </a-card>
            <a-card :bordered="false" title="Select Screen" :body-style="{ minHeight: '260px' }">
              <ScreenSelector @select="selectScreen" />
            </a-card>
            <a-card class="text-center">
              <a-button size="middle" class="mr-8">Cancel</a-button>
              <a-button type="primary" size="middle" htmlType="submit">Confirm</a-button>
            </a-card>
          </div>
        </a-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import DeviceColorPicker from '@/views/components/device-color-picker/DeviceColorPicker.vue';
import ScreenSelector from '@/views/components/screen-selector/ScreenSelector.vue';
import {
  createScreen,
  screenTypes,
  type ScreenType,
} from '@/views/components/screen-selector/data';
import configPng from '../assets/config.png';
import createPng from '../assets/create.png';
import { stageConfig } from '../data/stage';
import { isFinished } from '../painter';
import ResolutionVue from './resolution/Resolution.vue';
import { resolutionList, selectResolution } from './resolution/data';

const router = useRouter();
const screen = ref<ScreenType>();
const goBack = () => {
  router.go(-1);
};
const selectScreen = (data: ScreenType) => {
  createScreen(data);
  screen.value = data;
};

const nextStep = () => {
  if (!stageConfig.value.resolutionId) {
    selectResolution(resolutionList.value[0]);
  }
  if (!screen.value) {
    createScreen(screenTypes[0]);
  }
  isFinished.value = !isFinished.value;
};
</script>

<style lang="scss" scoped>
.create-painter {
  width: 100%;
  height: 100vh;
  background: #f5f2f3;
  background-image: url('../assets/background.webp');
  background-size: cover;
  background-repeat: no-repeat;

  .container {
    background: white;
    width: 1200px;
    height: 700px;
    border: 1px solid #e1e6ef;
    border-radius: var(--radius);
    overflow: hidden;
  }
  .core-head {
    font-size: 16px;
    padding: 0 18px;
    height: 50px;
    border-bottom: 1px solid #e1e6ef;
  }
  .sidebar {
    flex-basis: 300px;
    background-color: #eff0f0;
    border-right: 1px solid #e1e6ef;
  }
  .flex-body {
    height: calc(100% - 48px);
  }
}

::v-deep(.ant-card) {
  box-shadow: none;
}
</style>
