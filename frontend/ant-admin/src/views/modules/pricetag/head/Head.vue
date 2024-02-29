<template>
  <div class="mb-12">
    <a-card>
      <h4 class="text-bold text-16 mb-12">Tag list</h4>
      <a-flex justify="space-between" :align="'center'">
        <div>
          <a-button type="primary" ghost class="mr-8" @click="createTag">
            <PlusOutlined />
          </a-button>
          <a-input-search
            @search="refresh"
            placeholder="Please input keyword"
            style="width: 200px"
            v-model:value="keyword"
            allow-clear
          ></a-input-search>
          <!--  -->
          <a-popover trigger="click" placement="bottom" title="Filter" v-model:open="popover">
            <a-button type="link">
              More
              <DownOutlined />
            </a-button>
            <template #content>
              <a-card style="width: 300px" class="mb-12">
                <a-flex :gap="8">
                  <span>Scoped</span>
                  <a-select class="w-100" v-model:value="scoped" :options="scopeOptions"></a-select>
                </a-flex>
                <a-divider class="my-12"></a-divider>
                <div>
                  <div>Field</div>
                  <a-flex>
                    <a-checkbox-group :options="conditionOptions" v-model:value="filedList" />
                  </a-flex>
                </div>
              </a-card>
              <a-button type="primary" @click="search" block>Confirm</a-button>
            </template>
          </a-popover>
          <!--  -->
          <a-tooltip title="Refresh">
            <a-button type="link" @click="search" danger>
              <template #icon>
                <RedoOutlined />
              </template>
            </a-button>
          </a-tooltip>
        </div>
        <a-flex align="center">
          <a-button type="link" @click="setting">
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
              Hardware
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
              Export
              <DownOutlined />
            </a-button>
          </a-popover>
        </a-flex>
      </a-flex>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { openWin } from '@/data/config/window';
import { scopeOptions } from '@/data/options/esl';
import ColumnSetting from '@/views/components/column-setting/ColumnSetting.vue';
import { RedoOutlined, SettingFilled, type ExportOutlined } from '@ant-design/icons-vue';
import { useEventBus } from '@vueuse/core';
import TagForm from '../form/TagForm.vue';
import { resetTagFrom } from '../form/data';
import { tagColumns } from '../table/data';
import { conditionOptions, deviceList, exportList } from './data';

const scoped = ref<string>('0');
const keyword = ref<string>('');
const filedList = ref<number[]>([0, 1, 2, 3, 4, 5]);
const emit = defineEmits(['refresh']);

const popover = ref(false);
const setting = () => {
  openWin({
    component: markRaw(ColumnSetting),
    title: 'Column Setting',
    w: 600,
    h: 460,
    data: {
      columns: tagColumns,
      key: 'tag',
    },
  });
};
const bus = useEventBus('tagTable');
const clear = () => {
  scoped.value = '0';
  keyword.value = '';
  filedList.value = [0, 1, 2, 3, 4, 5];
  popover.value = false;
};
const search = () => {
  bus.emit({
    scoped: scoped.value,
    keyword: keyword.value,
    filedList: filedList.value,
  });
  popover.value = false;
};

const createTag = () => {
  openWin({
    component: markRaw(TagForm),
    title: 'Edit Tag',
  });
  resetTagFrom();
  // showTagForm.value = true;
};
const refresh = () => {
  clear();
  search();
};
</script>

<style lang="scss" scoped></style>
