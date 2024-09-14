<template>
  <a-card :body-style="{ padding: '1rem' }" class="layout-sidebar relative h-full px-4">
    <a-tabs default-active-key="1">
      <a-tab-pane key="1" tab="动态模板">
        <DynamicShapeContainer />
      </a-tab-pane>
      <a-tab-pane key="2" tab="图层配置">
        <SidebarLayer />
      </a-tab-pane>
    </a-tabs>
  </a-card>
</template>

<script setup lang="ts">
import SidebarLayer from '../modules/sidebar/SidebarLayer.vue';
import DynamicShapeContainer from '../modules/sidebar/DynamicShapeContainer.vue';
</script>

<style lang="scss" scoped>
.layout-sidebar {
  width: 400px;
  min-width: 320px;
  flex-basis: 400px;
}
</style>
