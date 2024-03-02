<template>
  <div>
    <TableHead title="Resolution List">
      <template #search>
        <a-flex :align="'center'" :gap="8">
          <a-button type="primary" @click="createNewResolution">
            Create
            <template #icon>
              <PlusOutlined />
            </template>
          </a-button>
          <a-divider type="vertical"></a-divider>
          <div class="flex gc-8">
            <a-button @click="loadResolutionData" :loading="tableLoading">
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
import { tableLoading } from '@/data/table/config';
import TableHead from '@/views/components/table-head/TableHead.vue';
import type { ReloadOutlined } from '@ant-design/icons-vue';
import { resetResolutionForm } from '../form/data';
import { openResolutionForm } from '../head/data';
import { loadResolutionData } from '../table/data';

const createNewResolution = () => {
  resetResolutionForm();
  openResolutionForm();
};
</script>

<style lang="scss" scoped></style>
