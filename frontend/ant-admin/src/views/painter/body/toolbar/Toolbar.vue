<template>
  <a-card :body-style="{ padding: 0 }" :bordered="false">
    <div class="toolbar flex justify-between px-12 align-center">
      <div>
        <h3 class="text-bold">Template Center</h3>
      </div>
      <div class="flex align-center gc-4">
        <template v-if="currentComponent">
          <Icon tips="Delete" @on-click="deleteShape(currentComponent.id)" color="var(--red)">
            <DeleteOutlined />
          </Icon>
          <Icon tips="Paste" @on-click="paste" v-if="copied.length > 0">
            <SnippetsOutlined />
          </Icon>
          <Icon tips="Copy component" @on-click="copy">
            <CopyOutlined />
          </Icon>
          <a-divider type="vertical"></a-divider>
        </template>

        <History />
        <template v-for="(item, key) in functions" :key="key">
          <a-tooltip :title="item.tip">
            <div class="icon" @click="item.action" :class="{ active: item.active() }">
              <component :is="item.icon"></component>
            </div>
          </a-tooltip>
        </template>
        <a-divider type="vertical"></a-divider>
        <!--  -->
        <a-dropdown>
          <div class="scale">
            <span>{{ (stageConfig.scale * 100).toFixed(2) }}%</span>
            <DownOutlined></DownOutlined>
          </div>
          <template #overlay>
            <a-menu>
              <a-menu-item
                v-for="(item, key) in viewOptions"
                :key="key"
                @click="stageConfig.scale = item.value"
              >
                {{ item.label }}
              </a-menu-item>
              <a-menu-divider />
              <a-menu-item @click="toCenter">fit</a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
        <a-divider type="vertical"></a-divider>
        <PreviewVue />
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import {
  CopyOutlined,
  DeleteOutlined,
  DownOutlined,
  SnippetsOutlined,
} from '@ant-design/icons-vue';
import { useCloned } from '@vueuse/core';
import { message } from 'ant-design-vue';
import { nanoid } from 'nanoid';
import { deleteShape } from '../../data/actions';
import { copied, currentComponent, currentStage, getZIndex } from '../../data/components';
import { stageConfig } from '../../data/stage';
import PreviewVue from '../preview/Preview.vue';
import History from './History.vue';
import { functions, viewOptions } from './data';

const emit = defineEmits(['to-center']);
const toCenter = () => {
  emit('to-center');
};

const copy = () => {
  if (currentComponent.value) copied.value = [useCloned(currentComponent.value).cloned.value];
  message.success('Copied');
};
const paste = () => {
  copied.value.forEach(e => {
    if (!currentStage.value || !currentStage.value.components) return;
    else {
      e.x += 2;
      e.y += 2;
      e.id = nanoid(8);
      e.z = getZIndex();
      currentStage.value.components.push({
        ...e,
      });
    }
  });
};
</script>

<style lang="scss" scoped>
@import './style';
</style>
