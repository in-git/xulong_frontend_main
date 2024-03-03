<template>
  <div class="painter-sidebar">
    <div>
      <a-tabs v-model:activeKey="activeKey">
        <a-tab-pane key="Component">
          <template #tab>
            <div class="ml-8 text-12">
              <CodeSandboxOutlined class="mx-0" />
              Component
            </div>
          </template>
        </a-tab-pane>
        <a-tab-pane key="Layer">
          <template #tab>
            <div class="text-12">
              <BorderlessTableOutlined class="mx-0" />
              Layer
            </div>
          </template>
        </a-tab-pane>
      </a-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { BorderlessTableOutlined, CodeSandboxOutlined } from '@ant-design/icons-vue';

const activeKey = ref('Component');
</script>

<style lang="scss" scoped>
.painter-sidebar {
  width: 260px;
  border-right: 1px solid #ddd;
  height: 100%;
}
</style>
