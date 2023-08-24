<template>
  <div>
    <a-modal v-model:visible="showFontModal" title="字体上传">
      <a-button size="mini" @click="upload">上传字体</a-button>
      <a-divider />
      <a-table :columns="columns"> </a-table>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { showFontModal } from "./bus";
import { columns } from "./columns";
import { queryFont, font } from "@/api/service/font/font";
import { Font } from "@/api/service/font/types";
import { useUploadFile } from "@/utils/file";
import { updateFile } from "@/api/service/utils";

const tableData = ref<Font[]>([]);
const form = ref({
  name: "",
});
const upload = async () => {
  const file = await useUploadFile(`.ttf`);
  const result = await updateFile(file);
  console.log(result);
  font;
};
onMounted(() => {
  queryFont().then((res) => {
    console.log(res);
    tableData.value = res.rows;
  });
});
</script>

<style lang="scss" scoped></style>
