<template>
  <div class="queue">
    <a-card size="small" :loading="tableConfig.loading">
      <a-table
        :pagination="{ pageSize: tableConfig.pageSize }"
        :columns="columns"
        :data="tableData"
        table-layout-fixed
      >
        <template #progress="{ record }">
          <a-progress
            :percent="progress(record).percent"
            :status="progress(record).status"
          />
        </template>
        <template #status="{ record }">
          <div class="flex gc-4 justify-center">
            <a-tag color="red" bordered>{{ record.timeout }}</a-tag>
            <a-tag color="green">{{ record.suc }}</a-tag>
            <a-tag color="orange">{{ record.wait }}</a-tag>
          </div>
        </template>
        <template #actions>
          <a-button size="mini">补发</a-button>
          <a-button size="mini" class="mr-8" type="primary">详情</a-button>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, computed } from 'vue';
  import { QueueGroup } from '@/api/service/sendqueue/types';
  import { groupsList } from '@/api/service/sendqueue/sendqueue';
  import { groupColumns } from './column';

  const tableData = ref<QueueGroup[]>([]);

  const tableConfig = ref({
    loading: true,
    pageSize: 20,
  });

  const progress = (record: QueueGroup) => {
    const percent = record.suc / record.total;
    let status: any = 'default';
    if (percent < 0.3) {
      status = 'danger';
    } else if (percent < 0.6) {
      status = 'warning';
    } else {
      status = 'success';
    }
    return {
      percent,
      status,
    };
  };
  const getList = async () => {
    const { rows } = await groupsList();
    tableData.value = rows;

    tableConfig.value.loading = false;
  };

  onMounted(() => {
    getList();
  });

  const columns = computed(() => {
    return groupColumns.map((e) => {
      e.align = 'center';
      e.slotName = e.dataIndex;
      return e;
    });
  });
</script>

<style lang="scss" scoped></style>
