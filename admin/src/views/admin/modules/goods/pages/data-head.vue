<template>
  <div>
    <a-card :title="t('商品信息')">
      <a-form :label-col="{ span: 1 }" label-align="left">
        <a-form-item :label="t('搜索')">
          <div class="flex gap-4">
            <div>
              <a-input
                placeholder=""
                v-model:value="query.goodsName"
                allow-clear
                @keydown.enter="search"
              ></a-input>
            </div>
            <a-button @click="search">{{ t('搜索') }}</a-button>
          </div>
        </a-form-item>
        <a-form-item :label="t('数据范围')">
          <Scope v-model:model-value="query.scope" @change="search"></Scope>
        </a-form-item>

        <a-form-item :label="t('商品分类')">
          <ClassifyOptions @change="search" v-model="query.category" />
        </a-form-item>

        <a-form-item :label="t('操作')">
          <div class="flex gap-4">
            <UploadGroup v-bind="createConfig" />
            <UploadGroup v-bind="updateConfig" />
          </div>
        </a-form-item>
      </a-form>
      <div class="flex justify-between">
        <div class="flex gap-4">
          <a-button type="primary" @click="create">{{ t('新建') }}</a-button>
          <a-button @click="list" :loading="table.loading">{{ t('刷新') }}</a-button>
        </div>
        <div class="flex gap-4">
          <a-dropdown>
            <a-button type="text">
              {{ t('共享') }}
              <DownOutlined class="text-[10px]" />
            </a-button>
            <template #overlay>
              <a-menu :items="productShareOptions"></a-menu>
            </template>
          </a-dropdown>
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
import { productShareOptions } from '../data/options';

const createConfig: UploadGroupParams = {
  downloadLink: `/goods/goods/xlsx`,
  uploadLink: `/goods/goods/xlsx`,
  uploadText: t('商品批量添加'),
  uploadType: '0',
  downloadType: '0',
  showResult: false,
};
const updateConfig: UploadGroupParams = {
  downloadLink: `/goods/goods/xlsx`,
  uploadLink: `/goods/goods/xlsx`,
  uploadText: t('商品批量改价'),
  uploadType: '1',
  downloadType: '1',
  showResult: false,
};
</script>

<style lang="scss" scoped></style>
