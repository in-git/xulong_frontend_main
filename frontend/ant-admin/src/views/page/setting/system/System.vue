<template>
  <div class="system p-4">
    <h3 class="p-4 mb-8 text-bold">Page setting</h3>
    <a-flex vertical :gap="12">
      <a-card>
        <a-flex justify="space-between" align="center">
          <div>Timeout</div>
          <div class="gc-8 flex">
            <a-auto-complete
              v-model:value.number="page.$state.timeout"
              :options="timeOptions"
              style="width: 160px"
              placeholder="please input number"
            />
            <a-tag>MS</a-tag>
          </div>
        </a-flex>
      </a-card>

      <a-card>
        <a-flex justify="space-between" align="center">
          <div>Server ip address</div>
          <a-auto-complete
            v-model:value="page.$state.baseUrl"
            :options="baseUrlOptions"
            style="width: 200px"
            placeholder="input here"
            @change="setBaseUrl"
          />
        </a-flex>
      </a-card>

      <a-card>
        <a-flex justify="space-between" align="center">
          <div>Web title</div>
          <div class="flex align-center gc-8">
            <a-input placeholder="Web title"></a-input>
            <a-button type="primary">Submit</a-button>
          </div>
        </a-flex>
      </a-card>

      <a-card title="Web Logo">
        <div class="upload flex flex-s flex-col">
          <div class="text-center">
            <div class="plus flex flex-s text-32">
              <PlusOutlined />
            </div>
            <div class="text-999 mt-12">web logo</div>
          </div>
        </div>
      </a-card>
    </a-flex>
  </div>
</template>

<script setup lang="ts">
import { pageStore } from '@/store/page/utils';
import axios from 'axios';
import { baseUrlOptions, timeOptions } from './data';

const page = pageStore();

const setBaseUrl = () => {
  axios.defaults.baseURL = page.$state.baseUrl;
};
</script>

<style lang="scss" scoped>
.system {
  background: #f5f5f5;
  height: 100%;
  .upload {
    height: 240px;
    border-radius: var(--radius);
    border: 2px dashed #eee;
    .plus {
      border: 1px dashed #ddd;
      height: 84px;
      color: #666;
      cursor: pointer;
      width: 84px;
    }
  }
}
</style>
