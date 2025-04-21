<template>
  <div>
    <a-card :title="t('基站管理')">
      <a-form :label-col="{ span: 1 }" label-align="left">
        <a-form-item :label="t('搜索')">
          <div class="flex gap-4">
            <div>
              <a-input
                placeholder=""
                v-model:value="query.stationName"
                allow-clear
                @keydown.enter="list"
              ></a-input>
            </div>
            <a-button @click="search">{{ t('搜索') }}</a-button>
          </div>
        </a-form-item>
        <a-form-item :label="t('数据范围')">
          <Scope @change="search" v-model="query.scope" />
        </a-form-item>
        <a-form-item :label="t('操作')">
          <div class="flex gap-4">
            <UploadGroup v-bind="migrationConfig" />
            <UploadGroup v-bind="storageConfig" />
          </div>
        </a-form-item>
      </a-form>
      <div class="flex justify-between">
        <div class="flex gap-4">
          <a-button type="primary" @click="create">{{ t('新建') }}</a-button>
          <a-button @click="list" :loading="table.loading">{{ t('刷新') }}</a-button>
        </div>
        <div class="flex gap-4">
          <a-popconfirm
            :title="t('是否执行操作')"
            @confirm="remove()"
            :disabled="table.keys.length === 0"
            placement="bottom"
          >
            <a-button shape="circle" danger type="link" :disabled="table.keys.length === 0">
              {{ t('批量删除') }}
            </a-button>
          </a-popconfirm>

          <TableFilter
            :raw="columns"
            v-model:columns="columnsRef"
            :module-name="table.moduleName"
          />
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import type { UploadGroupParams } from '@/api/modules/utils/files';
import { columns, columnsRef } from '../data/columns';
import { create, list, remove, search } from '../data/curd';
import { table, query } from '../data/data';
const { t } = useI18n();

const migrationConfig: UploadGroupParams = {
  uploadType: '',
  downloadType: '',
  downloadLink: '/station/station/shift/xlsx',
  uploadLink: '/station/station/shift/xlsx',
  uploadText: '转移',
  showResult: true,
};
const storageConfig: UploadGroupParams = {
  uploadType: '',
  downloadType: '',
  downloadLink: '/station/station/warehouse/xlsx',
  uploadLink: '/station/station/warehouse/xlsx',
  uploadText: '入库',
  showResult: true,
};
</script>

<style lang="scss" scoped></style>
