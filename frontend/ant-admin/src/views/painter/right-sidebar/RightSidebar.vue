<template>
  <div class="right-sidebar px-8">
    <a-tabs>
      <a-tab-pane key="Component">
        <template #tab>
          <div class="text-12">
            <SettingOutlined class="ml-4 mr-0" />
            Base Config
          </div>
        </template>
      </a-tab-pane>
      <a-tab-pane key="Stage">
        <template #tab>
          <div class="text-12">
            <BuildOutlined class="ml-4 mr-0" />
            Component Config
          </div>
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
