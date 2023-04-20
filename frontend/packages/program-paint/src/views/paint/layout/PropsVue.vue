<template>
  <div class="layout-props relative h-100">
    <!-- 分隔线 -->
    <a-tabs default-active-key="1" class="h-100">
      <a-tab-pane key="1" title="画板配置" style="height: 100%;"> <StageConfig /> </a-tab-pane>
      <a-tab-pane key="2" title="属性配置"> <PropsConfig /> </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import StageConfig from "@/views/paint/modules/props/StageConfig.vue";
import PropsConfig from "@/views/paint/modules/props/PropsConfig.vue";
</script>

<style lang="scss" scoped>
.layout-props {
  background-color: white;
  min-width: 260px;
}

</style>
