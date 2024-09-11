<template>
  <div>
    <a-card title="价签管理">
      <template #extra>
        <XVisible v-model="displayFilter" />
      </template>
      <a-form :label-col="{ span: 2 }" label-align="left" v-if="displayFilter">
        <a-form-item label="搜索">
          <div class="flex gap-4">
            <div>
              <a-input
                placeholder="请输入商品名称，模版名称，基站名称，标签名称，区域"
                v-model:value="query.keyword"
                allow-clear
                @keydown.enter="search"
              ></a-input>
            </div>
            <a-button @click="search">搜索</a-button>
          </div>
        </a-form-item>
        <a-form-item label="选择范围">
          <Scope @change="search" v-model="query.scope" />
        </a-form-item>
        <a-form-item label="门店">
          <StoreOptions v-model="query.filterId" @change="search" />
        </a-form-item>
        <a-form-item label="选择尺寸">
          <EslResolutions @change="search" v-model="query.resolutionId" />
        </a-form-item>
        <a-divider></a-divider>
        <a-form-item label="操作">
          <Operations></Operations>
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
import Operations from './operations.vue';
const displayFilter = ref(true);
</script>

<style lang="scss" scoped></style>
