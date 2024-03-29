<template>
  <div class="light-queue">
    <a-card class="mb-8">
      <h1>闪灯记录</h1>
      <div>
        <a-button> 刷新 </a-button>
      </div>
    </a-card>
    <SystemTable
      v-model:selectedKeys="lightQueueKeys"
      v-model:query="lightQueueQuery"
      :columns="lightQueueColumns"
      :table="lightQueueTable"
      :reload="getLightQueueList"
    >
      <template #optional="{ record }">
        <a-dropdown-button size="mini">
          操作
          <template #content>
            <a-menu style="width: 120px">
              <a-menu-item @click="record"> 删除 </a-menu-item>
            </a-menu>
          </template>
        </a-dropdown-button>
      </template>
    </SystemTable>
  </div>
</template>

<script setup lang="ts">
import SystemTable from "@/views/admin/components/SystemTable.vue";
import { lightQueueColumns } from "../data/column";
import { getLightQueueList } from "../data/curd";
import { lightQueueKeys, lightQueueQuery, lightQueueTable } from "../data/table";
</script>

<style lang="scss" scoped></style>
