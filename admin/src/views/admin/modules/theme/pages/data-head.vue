<template>
  <div>
    <a-card :title="t('主题模板')">
      <a-form :label-col="{ span: 2 }" label-align="left">
        <a-form-item :label="t('搜索')">
          <div class="flex gap-4">
            <div>
              <a-input
                placeholder=""
                v-model:value="query.themeName"
                allow-clear
                @keydown.enter="list"
              ></a-input>
            </div>
            <a-button @click="search">{{ t('搜索') }}</a-button>
          </div>
        </a-form-item>
        <a-form-item :label="t('数据范围')">
          <Scope v-model="query.scope" @change="search"></Scope>
        </a-form-item>
        <a-form-item :label="t('主题类型')">
          <ThemeTypeOptions
            type="select"
            class="w-[200px]"
            @change="search"
            v-model="query.category"
          ></ThemeTypeOptions>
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
import { columns, columnsRef } from '../data/columns';
import { create, list, remove, search } from '../data/curd';
import { table, query } from '../data/data';
const { t } = useI18n();
</script>

<style lang="scss" scoped></style>
