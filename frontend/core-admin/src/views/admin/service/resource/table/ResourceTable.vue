<template>
  <div class="resource-table px-8">
    <a-table
      v-model:selectedKeys="goodsData.selectedKeys"
      table-layout-fixed
      :data="goodsData.data"
      :loading="loading"
      :columns="goodsColumns"
      :bordered="false"
      size="medium"
      :scroll="{ y: '760px' }"
      page-position="bottom"
      row-key="goodsId"
      :pagination="{
        pageSize: goodsQuery.pageSize,
        total: goodsQuery.total,
        current: goodsQuery.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true
      }"
      :row-selection="{
        selectedRowKeys: goodsKeys
      }"
      @cell-click="cellClick"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
    >
      <template #video="{ record }">
        <div class="flex gc-12 justify-center h-100 align-center">
          <video
            v-if="record.goodsVideo"
            width="90"
            class="flex-1"
            height="120"
            controls
            :src="record.goodsVideo"
          ></video>
          <div class="create-button" @click="setVideo">
            <icon-plus />
          </div>
        </div>
      </template>

      <template #goodsPhoto="{ record }">
        <div class="flex justify-center">
          <a-image v-if="record.goodsPhoto" height="60" :src="record.goodsPhoto"></a-image>
          <div class="create-button" @click="setImage">
            <icon-plus />
          </div>
        </div>
      </template>

      <template #optional="{ record }">
        <a-dropdown-button>
          <a-button>同步</a-button>
          <template #content>
            <a-menu style="width: 120px">
              <a-menu-item @ok="del(record.goodsId)"> 删除</a-menu-item>
            </a-menu>
          </template>
        </a-dropdown-button>
      </template>
    </a-table>

    <FileSelector v-model:visible="selector.show" :type="selector.type" :max="1" @change="setSrc" />
  </div>
</template>

<script setup lang="ts">
import { delGoods, updateGoods } from "@/api/service/goods/goods";
import { Library } from "@/api/service/library/types";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import columns from "./columns";
import { cellClick, goodsData, goodsKeys, goodsQuery, loadGoods, loading } from "./data";

onMounted(async () => {
  await loadGoods();
});

const selector = ref({
  type: "",
  show: false,
  key: "goodsPhoto" // videoPhoto
});

const setSrc = async (library: Library[]) => {
  const src = library[0].uri;
  if (src && goodsData.value.current) {
    (goodsData.value.current as any)[selector.value.key] = src;
    const data = await updateGoods(goodsData.value.current);
    if (data.code === 200) {
      Message.success(data.msg);
    }
  }
};

const setVideo = async () => {
  selector.value.type = "1";
  selector.value.show = true;
  selector.value.key = "goodsVideo";
};
const setImage = async () => {
  selector.value.type = "0";
  selector.value.show = true;
  selector.value.key = "goodsPhoto";
};

const del = async (id: string) => {
  const { msg } = await delGoods([id]);
  await loadGoods();
  Message.success(msg);
};

const goodsColumns = columns.map((e) => {
  e.ellipsis = true;
  e.slotName = e.dataIndex;
  e.align = "center";
  return e;
});

const pageChange = (index: number) => {
  goodsQuery.value.pageNum = index;
  loadGoods();
};

const pageSizeChange = (size: number) => {
  goodsQuery.value.pageSize = size;
  loadGoods();
};
</script>

<style lang="scss" scoped>
.create-button {
  display: flex;
  align-items: center;
  border: 1px dashed #ddd;
  justify-content: center;
  height: 80px;
  width: 60px;
}
</style>
