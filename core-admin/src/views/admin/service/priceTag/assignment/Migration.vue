<template>
  <div class="migration">
    <BulkOperation url="/priceTag/priceTag/warehouse/xlsx" class="w-full" @success="onSuccess">
      <h3>上传文件，批量绑定LCD</h3>
    </BulkOperation>
    <a-modal v-model:visible="visible" :title="t['结果']">
      <div v-if="visible" class="flex gap-2">
        <UploadResult v-bind="uploadResult"></UploadResult>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import UploadResult from "@/components/bulkOperation/UploadResult.vue";
import { FileItem, Message } from "@arco-design/web-vue";

const t = translate("价签管理");
const visible = ref(false);

const uploadResult = ref();

const onSuccess = async (data: FileItem) => {
  uploadResult.value = data.response.data;
  visible.value = true;
  // Modal.success({
  //   'title':''
  // })
};
</script>

<style lang="scss" scoped>
.migration {
  background: var(--color-bg-3);
  @apply h-full justify-center items-center flex;
  .file {
    border: 2px dashed #aaa;
    background: var(--color-bg-3);
  }
}
</style>
