<template>
  <div>
    <a-modal v-model:visible="showFontModal" title="字体上传" width="600px">
      <div>
        <a-button size="mini" @click="upload">上传字体</a-button>
      </div>
      <a-divider />
      <a-table :columns="columns" :data="tableData">
        <template #optional="{ record }">
          <in-delete size="mini" @ok="del(record)"> 删除 </in-delete>
        </template>
      </a-table>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { showFontModal } from "./bus";
import { columns } from "./columns";
import { queryFont, font, deleteFont } from "@/api/service/font/font";
import { Font } from "@/api/service/font/types";
import { useUploadFile } from "@/utils/file";
import { updateFile } from "@/api/service/utils";
import { getResult } from "@/utils/form";
import InDelete from "../../components/InDelete.vue";
import { Message } from '@arco-design/web-vue';

const tableData = ref<Font[]>([]);


const getList = () => {
  queryFont().then((res) => {
    tableData.value = res.rows;
    getList();
  });
};
const upload = async () => {

  const file = await useUploadFile(`.ttf`);
  Message.success("正在上传")
  const result = await updateFile(file);
  const path = result.data.data;

  const res = await font({
    name: file.name.split(".")[0],
    path,
  });
  getResult(res, null, null);
};

const del = async (record: any) => {
  const result = await deleteFont(record.id);
  getResult(result, getList, null);
};
onMounted(() => {
  getList();
});
</script>

<style lang="scss" scoped></style>
