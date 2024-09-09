<template>
  <div>
    <a-card title="模版管理">
      <a-form :label-col="{ span: 2 }" label-align="left">
        <a-form-item label="搜索">
          <a-form>
            <a-form-item label="模版名称" class="mb-0">
              <a-input-search
                placeholder="请输入模版名称"
                v-model:value="query.templateName"
                allow-clear
                @keydown.enter="search"
                class="w-fit"
                @search="search"
              ></a-input-search>
            </a-form-item>
          </a-form>
        </a-form-item>
        <a-form-item label="选择范围">
          <Scope @change="search" v-model="query.scope" />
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
</script>

<style lang="scss" scoped></style>
