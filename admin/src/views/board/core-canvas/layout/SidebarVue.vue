<template>
  <a-card :body-style="{ padding: '0' }" class="layout-sidebar relative h-full px-4">
    <a-tabs default-active-key="1">
      <a-tab-pane key="1" :tab="t('动态模板')">
        <DynamicShapeContainer />
      </a-tab-pane>
      <a-tab-pane key="2" :tab="t('图层配置')">
        <SidebarLayer />
      </a-tab-pane>
    </a-tabs>
  </a-card>
</template>

<script setup lang="ts">
import SidebarLayer from '../modules/sidebar/SidebarLayer.vue';
import DynamicShapeContainer from '../modules/sidebar/DynamicShapeContainer.vue';

const { t } = useI18n();
</script>

<style lang="scss" scoped>
.layout-sidebar {
  width: 400px;
  min-width: 320px;
  flex-basis: 400px;
}
</style>
