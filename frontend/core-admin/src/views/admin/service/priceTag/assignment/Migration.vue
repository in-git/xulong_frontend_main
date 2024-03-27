<template>
  <div class="migration h-100 flex-s flex">
    <div class="file w-90 h-90 flex flex-s flex-col text-center gr-12">
      <icon-drive-file size="48" />
      <div>
        <a-button type="primary" @click="upload"> {{ t["上传文件"] }} <IconUpload /> </a-button>
      </div>
      <div>
        <a-link @click="download">
          <span class="text-12 text-blue">{{ t["下载excel"] }}</span>
        </a-link>
      </div>
    </div>
    <a-modal v-model:visible="visible" :title="t['结果']">
      <div v-if="visible" class="flex gc-8">
        <UploadResult v-bind="uploadResult"></UploadResult>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { fileTemplate, updateFile } from "@/api/service/utils";
import translate from "@/hook/useTranslate";
import { useUploadFile } from "@/utils/file";
import UploadResult from "@/views/admin/components/UploadResult.vue";
import { Message } from "@arco-design/web-vue";
import { ref } from "vue";

const t = translate("价签管理");
const visible = ref(false);

const uploadResult = ref();
const download = async () => {
  await fileTemplate("/priceTag/priceTag/shift/xlsx");
};
const upload = async () => {
  const file = await useUploadFile(".xls,.xlsx");
  const { data } = await updateFile(file, "/priceTag/priceTag/shift/xlsx", "0");
  if (data.code === 500) {
    Message.warning(data.msg);
    return;
  }
  uploadResult.value = data.data;
  visible.value = true;
  // Modal.success({
  //   'title':''
  // })
};
</script>

<style lang="scss" scoped>
.migration {
  background: var(--color-bg-3);
  height: calc(100%);
  .file {
    border: 2px dashed #aaa;
    background: var(--color-bg-3);
  }
}
</style>
