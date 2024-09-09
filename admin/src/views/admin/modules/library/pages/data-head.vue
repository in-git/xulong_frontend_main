<template>
  <div>
    <a-card title="素材库">
      <template #extra>
        <XVisible v-model="displayFilter" />
      </template>
      <a-form :label-col="{ span: 2 }" label-align="left" v-if="displayFilter">
        <a-form-item label="搜索">
          <div class="flex gap-4">
            <div>
              <a-input
                v-model:value="query.name"
                placeholder="请输入"
                allow-clear
                @keydown.enter="list"
              ></a-input>
            </div>
            <a-button @click="search">搜索</a-button>
          </div>
        </a-form-item>
        <a-form-item label="选择范围">
          <Scope v-model="query.scope" @change="search" />
        </a-form-item>
        <a-form-item label="尺寸大小">
          <a-radio-group
            class="w-fit"
            :options="listLibrarySizeOptions"
            v-model:value="query.sizeId"
            @change="search"
          />
        </a-form-item>
        <a-form-item label="选择类型">
          <a-radio-group
            button-style="outline"
            option-type="button"
            v-model:value="query.type"
            allow-clear
            :options="typeOptions"
            @change="list"
          />
        </a-form-item>
      </a-form>
      <div class="flex justify-between">
        <div class="flex gap-4">
          <a-button type="primary" @click="create">新建</a-button>
          <a-button @click="list" :loading="table.loading">刷新</a-button>
        </div>
        <div class="flex gap-4">
          <a-popconfirm
            title="将会删除多个数据"
            @confirm="remove()"
            :disabled="table.keys.length === 0"
            placement="bottom"
          >
            <a-button shape="circle" danger type="link" :disabled="table.keys.length === 0">
              批量删除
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
import { listLibrarySizeOptions, typeOptions } from '../data/options';

const displayFilter = ref(true);
</script>

<style lang="scss" scoped></style>
