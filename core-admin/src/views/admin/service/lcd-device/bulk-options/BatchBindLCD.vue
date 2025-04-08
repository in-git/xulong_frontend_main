<template>
  <div class="flex">
    <a-popover trigger="click" position="bottom">
      <a-button> {{ t["批量绑定LCD"] }} </a-button>
      <template #content>
        <div class="w-[300px]">
          <BulkOperation url="/media/device/xlsx">
            <h3>上传文件，批量绑定LCD</h3>
          </BulkOperation>
        </div>
      </template>
    </a-popover>
  </div>
  <a-modal v-model:visible="resultModel">
    <UploadResult v-bind="batchAddTagResult" />
  </a-modal>
</template>

<script setup lang="ts">
import { FileItem, Message } from "@arco-design/web-vue";

const t = translate("系统主页");
const batchAddTagResult = ref();
const resultModel = ref();
</script>

<style lang="scss" scoped></style>
