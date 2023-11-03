<template>
  <div>
    <a-table :data="tableData" :columns="columns">
      <template #actions="{ record }">
        <a-button size="mini" @click="active(record)">审核</a-button>
      </template>
      <template #status="{ record }">
        <a-tag>{{ record.status === 0 ? '是' : '否' }}</a-tag>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { saasMapList, auditActive } from '@/api/service/audit/audit';
  import { IAudit } from '@/api/service/audit/types';
  import { Message } from '@arco-design/web-vue';

  const tableData = ref<IAudit[]>([]);
  const columns = [
    { title: 'UID', dataIndex: 'uid' },
    // { title: "Parent UID", dataIndex: "parentUid" },
    { title: 'Platform', dataIndex: 'platform' },
    { title: 'Extend Params', dataIndex: 'extendParams', tootips: true },
    // { title: "用户ID", dataIndex: "userId" },
    // { title: "重试次数", dataIndex: "retryTm" },
    // { title: "通知", dataIndex: "notice" },
    // { title: "SID", dataIndex: "sid" },
    { title: '状态', dataIndex: 'status', slotName: 'status' },
    {
      title: '操作',
      slotName: 'actions',
    },
  ];
  const getList = () => {
    saasMapList({
      pageNum: 1,
      pageSize: 10,
    }).then((res) => {
      tableData.value = res.rows;
    });
  };
  onMounted(() => {
    getList();
  });

  const active = (config: IAudit) => {
    auditActive({
      extendParams: config.extendParams,
      uid: config.uid,
    }).then((res) => {
      Message.info(res.msg);
      getList();
    });
  };
</script>

<style lang="scss" scoped></style>
