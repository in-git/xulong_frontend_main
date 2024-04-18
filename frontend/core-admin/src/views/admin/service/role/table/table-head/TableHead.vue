<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 角色管理 </template>

      <a-form :model="{}" label-align="left">
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item label="角色名" label-col-flex="80px">
              <a-input
                v-model="query.roleName"
                allow-clear
                placeholder="请输入角色名"
                @keydown.enter="list"
              />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button>刷新</a-button>
              <a-button type="primary">查询</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="showForm = true">
            新建
            <template #icon>
              <IconPlus />
            </template>
          </a-button>
          <a-button @click="list">刷新</a-button>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { list } from "../../data/curd";
import { showForm } from "../../data/form";
import { query } from "../../data/table";
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
