<template>
  <div class="table-container">
    <a-card :bordered="false" class="mb-12">
      <div class="flex justify-between">
        <div class="flex gc-4">
          <a-button v-auth type="primary" @click="openModal">
            {{ tc["新增"] }}
          </a-button>
          <a-button @click="getStationList">
            {{ tc["刷新"] }}
          </a-button>
          <div class="flex align-center">
            <a-select
              v-model="stationQuery.scope"
              placeholder="请选择"
              style="width: 120px"
              :options="scopeOptions"
              @change="getStationList"
            >
            </a-select>
          </div>
        </div>
        <div>
          <a-button v-auth="getUserInfo()" @click="allocate">分配</a-button>
          <InDelete v-auth :disabled="selectedKeys.length <= 0" @ok="delByIds" />
        </div>
      </div>
    </a-card>

    <StationTable></StationTable>
    <a-modal
      v-model:visible="showStation"
      :draggable="true"
      :title="t['操作']"
      :footer="false"
      :mask-closable="false"
      width="800px"
    >
      <StationForm />
    </a-modal>
    <a-modal v-model:visible="showAllocatedModal" width="800px" title="分配中心">
      <Allocate />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { delStation, getStationNews } from "@/api/service/station/station";
import { NewStation } from "@/api/service/station/types";
import { scopeOptions } from "@/data/system/selection";
import useTableConfig from "@/hook/useTableConfig";
import translate from "@/hook/useTranslate";
import { getUserInfo } from "@/store/modules/user/utils";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import Allocate from "./allocate/Allocate.vue";
import { getStationList, showStation, stationQuery } from "./data";
import StationForm from "./form/Form.vue";
import { resetForm } from "./form/data";
import StationTable from "./table/Table.vue";
import { stationColumns } from "./table/data";

const t = translate("基站管理");
const tc = translate("公共模块");
const newStationList = ref<Array<NewStation>>();
const showAllocatedModal = ref(false);

const allocate = () => {
  showAllocatedModal.value = true;
};

const openModal = () => {
  resetForm();
  showStation.value = true;
};
const { selectedKeys } = useTableConfig(stationColumns);

const delByIds = async (id: string) => {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  const result = await delStation(ids);
  selectedKeys.value = [];
};
getStationNews().then((res) => {
  newStationList.value = res.data;
});
onMounted(() => {
  getStationList();
});
</script>

<style scoped lang="scss"></style>
