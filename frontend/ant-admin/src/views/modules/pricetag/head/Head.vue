<template>
  <div class="mb-12">
    <a-card>
      <h4 class="text-bold text-16 mb-12">Tag list</h4>
      <a-flex justify="space-between" :align="'center'">
        <div>
          <a-select style="width: 120px" v-model:value="value2" :options="options1"></a-select>
          <a-input-search placeholder="Please input keyword" style="width: 200px"></a-input-search>
          <a-button type="link">
            高级
            <DownOutlined />
          </a-button>
        </div>
        <a-flex align="center">
          <a-button type="link">
            <template #icon>
              <SettingFilled />
            </template>
            Setting
          </a-button>
          <a-divider type="vertical"></a-divider>
          <a-popover title="Hardware" placement="bottom" trigger="click">
            <template #content>
              <a-menu>
                <a-menu-item v-for="item in deviceList" :key="item.key">
                  {{ item.title }}
                </a-menu-item>
              </a-menu>
            </template>
            <template #icon>
              <DesktopOutlined />
            </template>
            <a-button type="text">
              硬件
              <DownOutlined />
            </a-button>
          </a-popover>
          <!-- Export file -->
          <a-popover title="Export" placement="bottom" trigger="click">
            <template #content>
              <a-menu>
                <a-menu-item v-for="item in exportList" :key="item.key">
                  {{ item.title }}
                </a-menu-item>
              </a-menu>
            </template>
            <a-button type="text">
              <ExportOutlined />
              导出
              <DownOutlined />
            </a-button>
          </a-popover>
          <a-tooltip title="Refresh">
            <a-button type="ghost" @click="refresh">
              <template #icon>
                <RedoOutlined />
              </template>
            </a-button>
          </a-tooltip>
        </a-flex>
      </a-flex>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { RedoOutlined, SettingFilled, type ExportOutlined } from '@ant-design/icons-vue';
import { useEventBus } from '@vueuse/core';
import type { SelectProps } from 'ant-design-vue/es/vc-select/Select';
import { deviceList, exportList } from './data';

const value2 = ref('lucy');
const emit = defineEmits(['refresh']);

const bus = useEventBus('tagTable');
const options1 = ref<SelectProps['options']>([
  {
    value: 'jack',
    label: 'Jack',
  },
  {
    value: 'lucy',
    label: 'Lucy',
  },
  {
    value: 'disabled',
    label: 'Disabled',
    disabled: true,
  },
]);

const refresh = () => {
  bus.emit('refresh');
};
</script>

<style lang="scss" scoped></style>
