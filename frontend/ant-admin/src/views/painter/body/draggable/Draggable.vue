<template>
  <div>
    <VueDraggable
      v-for="item in screenList"
      @activated="onStageActivated(item)"
      :id="[`${item.id}`]"
      :key="item.id"
      v-model:x="item.x"
      v-model:y="item.y"
      v-model:w="item.w"
      v-model:h="item.h"
      :scale="stageConfig.scale"
      :draggable="false"
      handles-border="none"
      style="border: none"
      class-name-active="stage-active"
      :resizable="false"
      @click.stop="panel = 'stage'"
      :style="{
        background: item.backgroundColor,
      }"
    >
      <div class="disabled" v-if="!item.active"></div>
      <SubComponents :children="item.components || []" :id="item.id" />
      <GroupVue :data="groupConfig" :id="item.id" />
      <!--  -->
    </VueDraggable>
  </div>
</template>

<script setup lang="ts">
import VueDraggable from 'draggable-resizable-vue3';
import { currentStage, screenList } from '../../data/components';
import { stageConfig } from '../../data/stage';
import { panel } from '../../right-sidebar/data';
import type { DraggableProps } from '../../types/types';
import GroupVue from '../group/Group.vue';

import { groupConfig } from '../group/data';
import SubComponents from './SubComponents.vue';

const onStageActivated = (item: DraggableProps) => {
  screenList.value.forEach(e => {
    e.active = false;
  });
  item.active = true;

  currentStage.value = item;
  panel.value = 'stage';
};
</script>

<style lang="scss" scoped>
@import './style';
</style>
