<template>
  <div class="right-sidebar px-8">
    <a-tabs>
      <a-tab-pane key="stage" tab="Stage Config">
        <StageConfig />
      </a-tab-pane>
      <a-tab-pane key="Component" tab="Component Config">
        <ComponentConfig />
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import ComponentConfig from './component-config/ComponentConfig.vue';
import StageConfig from './stage-config/StageConfig.vue';
</script>

<style lang="scss" scoped>
.right-sidebar {
  border-left: 1px solid #ddd;
  height: 100%;
  width: 380px;
}
</style>
