<template>
  <div class="painter-sidebar px-8">
    <div>
      <a-tabs v-model:activeKey="activeKey">
        <a-tab-pane key="Component">
          <template #tab>
            <div class="ml-8 text-12">
              <CodeSandboxOutlined class="mx-0" />
              Component
            </div>
          </template>
          <!--  -->
          <a-card :bordered="false" title="Base Component">
            <ul class="component-list">
              <li v-for="item in componentList" :key="item.value" @click="createShape(item)">
                <img :src="item.image" width="24" alt="" />
                <div class="text-999 text-12">{{ item.label }}</div>
              </li>
            </ul>
          </a-card>
          <!--  -->
          <a-card class="mt-8" title="Dynamic list">
            <ul class="component-list">
              <li>
                <img :src="textPng" width="32" />
                <div class="text-999">Text</div>
              </li>
            </ul>
          </a-card>
        </a-tab-pane>

        <!--  -->
        <a-tab-pane key="Layer">
          <template #tab>
            <div class="text-12">
              <BorderlessTableOutlined class="mx-0" />
              Layer
            </div>
          </template>
          <Layer />
        </a-tab-pane>
      </a-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { BorderlessTableOutlined, CodeSandboxOutlined } from '@ant-design/icons-vue';
import textPng from '../assets/text.png';
import { componentList, createShape } from './data';
import Layer from './layer/Layer.vue';
const activeKey = ref('Component');
</script>

<style lang="scss" scoped>
.painter-sidebar {
  width: 260px;
  border-right: 1px solid #ddd;
  height: 100%;
  .component-list {
    display: grid;
    gap: 8px;
    grid-template-columns: repeat(auto-fit, minmax(48px, 0.33fr));
    li {
      width: 100%;
      text-align: center;
      background: #f7f7f7;
      min-height: 36px;
      padding: 4px 0;
      border-radius: var(--radius);
      cursor: pointer;
      &:hover {
        background: #e5e5e5;
        div {
          color: #333;
        }
      }
    }
  }
}

::v-deep(.ant-card) {
  box-shadow: none !important;
}
</style>
