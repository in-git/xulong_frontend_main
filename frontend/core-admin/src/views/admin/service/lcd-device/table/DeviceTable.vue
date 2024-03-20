<template>
  <div class="device-table">
    <a-table :data="tableData"></a-table>
  </div>
</template>

<script setup lang="ts">
import { mediaDeviceList } from "@/api/service/device/device";
import { IQueryParams } from "@/interface/http/IAxios";
import { onMounted, ref } from "vue";

const query = ref<IQueryParams>({
  keyword: "",
  mType: [0, 1, 2, 3, 4, 5],
  total: 0,
  pageNum: 1,
  pageSize: 20
});

const tableData = ref<Array<any>>([]);
const getList = async () => {
  const data = await mediaDeviceList(query.value);
  console.log(data);
};
onMounted(() => {
  getList();
});
</script>

<style lang="scss" scoped></style>
