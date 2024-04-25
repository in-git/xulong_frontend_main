<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 角色管理 </template>

      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="create">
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
import { create, list } from "../../data/curd";
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
