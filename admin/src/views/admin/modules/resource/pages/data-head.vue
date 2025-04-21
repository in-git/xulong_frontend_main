<template>
  <div>
    <a-card :title="t('商品素材')">
      <a-form :label-col="{ span: 1 }" label-align="left">
        <a-form-item :label="t('搜索')">
          <div class="flex gap-4">
            <div>
              <a-input
                v-model:value="query.goodsName"
                placeholder="请输入商品名称"
                allow-clear
                @keydown.enter="list"
              ></a-input>
            </div>
            <a-button @click="search">{{ t('搜索') }}</a-button>
          </div>
        </a-form-item>
        <a-form-item :label="t('数据范围')">
          <Scope v-model:model-value="query.scope" @change="search"></Scope>
        </a-form-item>
        <a-form-item :label="t('操作')">
          <a-button-group>
            <a-button type="ghost" class="bg-yellow-500 text-white">
              {{ t('同步门店素材') }}
            </a-button>
            <a-button @click="match">{{ t('自动匹配') }}</a-button>
          </a-button-group>
        </a-form-item>
      </a-form>
      <div class="flex justify-between">
        <div class="flex gap-4">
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
import { notify } from '@/utils/common/common';
import { columns, columnsRef } from '../data/columns';
import { create, list, remove, search } from '../data/curd';
import { table, query } from '../data/data';
const { t } = useI18n();
import { goodsAutoMatch } from '@/api/modules/data/goods';

const match = async () => {
  const { data } = await goodsAutoMatch();
  notify(data);
};

const asyncStore = () => {};
</script>

<style lang="scss" scoped></style>
