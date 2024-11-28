<template>
  <div>
    <div>
      <a-popover position="bl" trigger="click">
        <a-button>{{ tc["新增"] }}</a-button>
        <template #content>
          <div>
            <common-upload multiple @success="success" accept=".ttf" />
          </div>
        </template>
      </a-popover>
    </div>
    <a-divider />
    <a-table
      :pagination="{
        pageSize: query.pageSize,
        current: query.pageNum
      }"
      :columns="watchColumn"
      :data="tableData.data"
      table-layout-fixed
    >
      <template #optional="{ record }">
        <in-delete @ok="del(record)"> 删除 </in-delete>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { deleteFont, font, queryFont } from "@/api/service/font/font";
import { Font } from "@/api/service/font/types";
import { updateFile } from "@/api/service/utils";

import { useUploadFile } from "@/utils/file";
import { getResult } from "@/utils/form";
import InDelete from "@/views/admin/components/InDelete.vue";
import { FileItem, Message } from "@arco-design/web-vue";

import { columns } from "./columns";

const watchColumn = useTranslateTable("字体", columns);
const tableData = useTable<Font>();

const query = useQuery();
const t = translate("字体");
const tc = translate("公共模块");

const getList = () => {
  queryFont(query.value).then((res) => {
    tableData.value.data = res.rows;
    query.value.total = res.total;
  });
};
const success = (data: FileItem) => {};
const upload = async () => {
  const file = await useUploadFile(`.ttf`);
  Message.success("正在上传");
  const result = await updateFile(file);
  const path = result.data.data;

  const res = await font({
    name: file.name.split(".")[0],
    path
  });
  getResult(res, getList, null);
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
