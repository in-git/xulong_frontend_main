<template>
  <a-card :body-style="{ padding: 0 }" :bordered="false">
    <div class="toolbar flex justify-between px-12 align-center">
      <div>
        <h3 class="text-bold">Template Center</h3>
      </div>
      <div class="flex align-center gc-4">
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
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import { DownOutlined } from '@ant-design/icons-vue';
import { stageConfig } from '../../data/stage';
import History from './History.vue';
import { functions, viewOptions } from './data';

const emit = defineEmits(['to-center']);
const toCenter = () => {
  emit('to-center');
};
</script>

<style lang="scss" scoped>
@import './style';
</style>
