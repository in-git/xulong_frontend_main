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
          <ComponentList />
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

import ComponentList from './component-list/ComponentList.vue';
import Layer from './layer/Layer.vue';
const activeKey = ref('Component');
</script>

<style lang="scss" scoped>
.painter-sidebar {
  width: 260px;
  border-right: 1px solid #ddd;
  height: 100%;
}

::v-deep(.ant-card) {
  box-shadow: none !important;
}
</style>
