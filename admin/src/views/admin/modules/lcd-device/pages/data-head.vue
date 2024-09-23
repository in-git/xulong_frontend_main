<template>
  <div>
    <a-card :title="t('设备')">
      <template #extra>
        <XVisible v-model:value="displayFilter" />
      </template>
      <a-form :label-col="{ span: 2 }" label-align="left" v-if="displayFilter">
        <a-form-item :label="t('搜索')">
          <div class="flex gap-4">
            <div>
              <a-input
                placeholder=""
                v-model:value="query.keyword"
                allow-clear
                @keydown.enter="list"
              ></a-input>
            </div>
            <a-button @click="search">{{ t('搜索') }}</a-button>
          </div>
        </a-form-item>

        <a-form-item label="选择范围">
          <Scope v-model="query.scope" @change="search"></Scope>
        </a-form-item>
        <a-form-item :label="t('设备尺寸')">
          <LibrarySizeOptions v-model="query.resolutionId" @change="search"></LibrarySizeOptions>
        </a-form-item>
        <a-form-item :label="t('操作')">
          <ExcelVue></ExcelVue>
        </a-form-item>
        <div v-admin>
          <a-form-item label="管理员">
            <ActionVue></ActionVue>
          </a-form-item>
        </div>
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
const { t } = useI18n();
import ExcelVue from './excel.vue';
import ActionVue from './actions.vue';

const displayFilter = ref(true);
</script>

<style lang="scss" scoped></style>
