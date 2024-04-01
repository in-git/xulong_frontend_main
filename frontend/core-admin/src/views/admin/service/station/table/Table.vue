<template>
  <div>
    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        v-model:selectedKeys="selectedKeys"
        :loading="stationLoading"
        page-position="bottom"
        :bordered="false"
        size="small"
        :columns="watchColumn"
        column-resizable
        :data="stationData"
        :row-selection="rowSelection"
        row-key="stationId"
        :scroll="{ x: '100%', y: '740px' }"
        :pagination="{
          pageSize: stationQuery.pageSize,
          total: stationQuery.total,
          current: stationQuery.pageNum,
          showJumper: true,
          showTotal: true
        }"
        @page-change="pageChange"
      >
        <template #status="{ record }">
          <a-tag :color="record.status === '0' ? 'green' : 'red'">
            {{ isOnline(record.status) }}
          </a-tag>
        </template>
        <template #optional="{ record }">
          <div class="flex justify-center gc-4">
            <a-link @click="editItem(record)">
              {{ tc["编辑"] }}
            </a-link>
            <span v-auth>
              <InDelete @ok="delByIds(record.stationId)">
                {{ tc["删除"] }}
              </InDelete>
            </span>
          </div>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { delStation, getStationNews } from "@/api/service/station/station";
import { NewStation, Station } from "@/api/service/station/types";
import { isOnline } from "@/data/system/status";
import useTableConfig from "@/hook/useTableConfig";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import InDelete from "@/views/admin/components/InDelete.vue";
import { onMounted, ref } from "vue";
import { getStationList, showStation, stationData, stationLoading, stationQuery } from "../data";
import { stationForm } from "../form/data";
import { stationColumns } from "./data";

const watchColumn = useTranslateTable("基站管理", stationColumns);
const tc = translate("公共模块");
const newStationList = ref<Array<NewStation>>();

/**
 * 注释:编辑模块
 *
 * */
const editItem = (item: Station) => {
  stationForm.value = {
    ...item
  };
  showStation.value = true;
};
const { rowSelection, selectedKeys, comTableConfig } = useTableConfig(stationColumns);

function pageChange(index: number) {
  stationQuery.value.pageNum = index;
  getStationList();
}

async function delByIds(id: string) {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  const result = await delStation(ids);
  selectedKeys.value = [];
}
getStationNews().then((res) => {
  newStationList.value = res.data;
});
onMounted(() => {
  getStationList();
});
</script>

<style lang="scss" scoped></style>
