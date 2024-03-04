<template>
  <div class="right-sidebar px-8">
    <a-tabs>
      <a-tab-pane key="Component">
        <template #tab>
          <SettingOutlined class="ml-4 mr-0" />
          Base Config
        </template>
      </a-tab-pane>
      <a-tab-pane tab="Component Config" key="Stage">
        <template #tab>
          <BuildOutlined class="ml-4 mr-0" />
          Component Config
        </template>
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { BuildOutlined, SettingOutlined } from '@ant-design/icons-vue';
</script>

<style lang="scss" scoped>
.right-sidebar {
  border-left: 1px solid #ddd;
  height: 100%;
  width: 320px;
}
</style>
