<template>
  <div>
    <a-card :title="t('价签管理')">
      <template #extra>
        <XVisible v-model="displayFilter" />
      </template>
      <a-form :label-col="{ span: 3 }" label-align="left" v-if="displayFilter">
        <a-form-item :label="t('搜索')">
          <div class="flex gap-4">
            <div>
              <a-input
                placeholder="请输入商品名称，模版名称，基站名称，标签名称，区域"
                v-model:value="query.keyword"
                allow-clear
                @keydown.enter="search"
              ></a-input>
            </div>
            <a-button @click="search">{{ t('搜索') }}</a-button>
          </div>
        </a-form-item>
        <a-form-item :label="t('数据范围')">
          <Scope @change="search" v-model="query.scope" />
        </a-form-item>
        <a-form-item :label="t('门店')">
          <StoreOptions
            component="select"
            class="w-[300px]"
            v-model="query.filterId"
            @change="search"
          />
        </a-form-item>
        <a-form-item :label="t('尺寸')">
          <EslResolutions @change="search" v-model="query.resolutionId" />
        </a-form-item>
        <more />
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
import { columns, columnsRef } from '../data/columns';
import { create, list, remove, search } from '../data/curd';
import { table, query } from '../data/data';
import more from './sub-pages/more.vue';

const { t } = useI18n();
const displayFilter = ref(true);
</script>

<style lang="scss" scoped></style>
