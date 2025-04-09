<template>
  <div class="allocate">
    <BulkOperation url="/station/station/warehouse/xlsx" @success="success">
      <h3>上传文件，批量入库</h3>
    </BulkOperation>
    <a-modal v-model:visible="modal" title="Result">
      <template v-if="result">
        <UploadResult v-bind="result" />
      </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { FileItem, Message } from "@arco-design/web-vue";
const t = translate("基站管理");

const modal = ref(false);
const result = ref();
const targetStore = ref<string>("");
const success = (data: FileItem) => {
  result.value = data.response.data;
  modal.value = true;
};
</script>

<style lang="scss" scoped>
.upload {
  height: 200px;
  border: 1px dashed #ddd;
  cursor: pointer;
}
</style>
