<template>
  <div class="p-16">
    <div class="flex justify-between">
      <a-button type="primary" @click="newItem">新增</a-button>
      <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="initColums()"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="resolutionId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
      }"
    >
    </a-table>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { resetForm } from "@/utils/form";
import { formModal } from "./form";
import { columns } from "./columns";
import { ref } from "vue";
import { listRole } from "@/api/service/user/roles";
import InDelete from "../../components/InDelete.vue";
import { onMounted } from "vue";
const { tableConfig, rowSelection, selectedKeys, comTableConfig, initColums } =
  useTableConfig(columns);

const tableData = ref();
/**
 * todo: 新增一项
 *
 * */
const newItem = () => {
  resetForm(formModal.value);
  formModal.value.show = true;
};

/**
 * todo:
 *
 * */
const getList = () => {
  listRole().then((res) => {
    tableData.value = res.rows;
  });
};
function pageChange(index: number) {
  tableConfig.value.current = index;
  getList();
}

async function delByIds(id: string) {}
onMounted(() => {
  getList();
});
</script>

<style lang="scss" scoped></style>
