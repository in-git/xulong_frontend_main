<template>
  <div class="layout-sidebar relative h-100">
    <a-tabs default-active-key="1">
      <a-tab-pane key="1" :title="t['动态模板']">
        <DynamicShapeContainer />
      </a-tab-pane>
      <a-tab-pane key="2" :title="t['图层配置']"> <SidebarLayer /> </a-tab-pane>
      <!-- <a-tab-pane key="3" :title="t['模板列表']">
        <SidebarAsstes />
      </a-tab-pane> -->
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
  import SidebarLayer from '@/views/paint/modules/sidebar/SidebarLayer.vue';
  import SidebarAsstes from '@/views/paint/modules/sidebar/SidebarAsstes.vue';
  import DynamicShapeContainer from '@/views/paint/modules/sidebar/DynamicShapeContainer.vue';
  import translate from '@/hook/useTranslate';

  const t = translate('模板模块');
</script>

<style lang="scss" scoped>
  .layout-sidebar {
    color: var(--color-text-1);
    background: var(--color-bg-3);
    .left-divider {
      height: 100%;

      width: 4px;
      cursor: ew-resize;
      position: absolute;
      top: 0;
      left: 100%;
      z-index: 10;
    }
  }
</style>
