<template>
  <div>
    <TableHead title="Resolution List">
      <template #search>
        <a-flex :align="'center'" :gap="8">
          <a-button type="primary" @click="openResolutionForm">
            Create
            <template #icon>
              <PlusOutlined />
            </template>
          </a-button>
          <a-divider type="vertical"></a-divider>
          <div class="flex gc-8">
            <a-button @click="loadResolutionData" :loading="resolutionLoading">
              Refresh
              <template #icon>
                <ReloadOutlined />
              </template>
            </a-button>
          </div>
        </a-flex>
      </template>
    </TableHead>
  </div>
</template>

<script setup lang="ts">
import TableHead from '@/views/components/table-head/TableHead.vue';
import type { ReloadOutlined } from '@ant-design/icons-vue';
import { openResolutionForm } from '../head/data';
import { loadResolutionData, resolutionLoading } from '../table/data';
</script>

<style lang="scss" scoped></style>
