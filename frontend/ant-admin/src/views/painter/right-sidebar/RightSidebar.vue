<template>
  <div class="right-sidebar">
    <a-tabs v-model:active-key="panel">
      <a-tab-pane key="stage">
        <StageConfig />
        <template #tab>
          <span class="text-12 ml-8">Stage Config</span>
        </template>
      </a-tab-pane>
      <a-tab-pane key="component" :disabled="!currentComponent">
        <template #tab>
          <span class="text-12">Component Config</span>
        </template>
        <ComponentConfig />
      </a-tab-pane>
      <a-tab-pane key="group" :disabled="disableGroup">
        <template #tab>
          <span class="text-12">Group</span>
        </template>
        <GroupVue />
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import ComponentConfig from './component-config/ComponentConfig.vue';
/*  */
import { panel } from './data';
import StageConfig from './stage-config/StageConfig.vue';

import { groupConfig } from '../body/group/data';
import { currentComponent } from '../data/components';
import GroupVue from './group/Group.vue';

const disableGroup = computed(() => {
  return groupConfig.value.selectedComponents.length === 0;
});
</script>

<style lang="scss" scoped>
.right-sidebar {
  border-left: 1px solid #ddd;
  height: 100%;
  width: 380px;
  position: relative;
  overflow-y: auto;
  ::v-deep(.ant-tabs-nav) {
    position: sticky !important;
    z-index: 10;
    background: white;
    top: 0;
  }
}
</style>
