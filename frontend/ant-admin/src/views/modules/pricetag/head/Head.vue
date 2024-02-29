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
            @search="search"
            placeholder="Please input keyword"
            style="width: 200px"
            v-model:value="tagQuery.keyword"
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
                  <a-select
                    class="w-100"
                    v-model:value="tagQuery.scope"
                    :options="scopeOptions"
                  ></a-select>
                </a-flex>
                <a-divider class="my-12"></a-divider>
                <div>
                  <div>Field</div>
                  <a-flex>
                    <a-checkbox-group :options="conditionOptions" v-model:value="tagQuery.mType" />
                  </a-flex>
                </div>
              </a-card>
              <a-button type="primary" @click="search" block>Confirm</a-button>
            </template>
          </a-popover>
          <!--  -->
          <a-tooltip title="Refresh">
            <a-button type="link" @click="clear" danger>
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
import { scopeOptions } from '@/data/options/management';
import ColumnSetting from '@/views/components/column-setting/ColumnSetting.vue';
import { RedoOutlined, SettingFilled, type ExportOutlined } from '@ant-design/icons-vue';
import TagForm from '../form/TagForm.vue';
import { resetTagFrom } from '../form/data';
import { loadTagData, resetTagQuery, tagColumns, tagQuery } from '../table/data';
import { conditionOptions, deviceList, exportList } from './data';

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
const clear = () => {
  resetTagQuery();
  loadTagData();
  popover.value = false;
};
const search = () => {
  popover.value = false;
  loadTagData();
};

const createTag = () => {
  openWin({
    component: markRaw(TagForm),
    title: 'Edit Tag',
  });
  resetTagFrom();
};
</script>

<style lang="scss" scoped></style>
