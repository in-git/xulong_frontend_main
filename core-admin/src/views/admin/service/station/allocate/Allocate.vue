<template>
  <div class="allocate">
    <a-tabs>
      <a-tab-pane key="file" :title="t['批量迁移']">
        <div
          class="upload flex justify-center items-center flex-col"
          @click="uploadFile('/station/station/shift/xlsx')"
        >
          <IconPlus class="text-[24px]" />
          <div>{{ t["批量迁移"] }}</div>
          <div class="mt-3">
            <a-link type="text" class="text-[12px]" @click.stop="transferTemplateDownload">
              {{ t["批量迁移模板"] }} <IconDownload />
            </a-link>
          </div>
        </div>
      </a-tab-pane>
      <a-tab-pane key="allocate" title="入库">
        <div
          v-auth
          class="upload flex justify-center items-center flex-col"
          @click="uploadFile('/station/station/warehouse/xlsx')"
        >
          <IconPlus class="text-[24px]" />
          <div>{{ t["上传"] }}</div>
          <div class="mt-3">
            <a-link
              type="text"
              class="text-[12px]"
              @click.stop="fileTemplate('/station/station/warehouse/xlsx')"
            >
              {{ t["入库模板"] }} <IconDownload />
            </a-link>
          </div>
        </div>
      </a-tab-pane>
    </a-tabs>

    <a-modal v-model:visible="modal" title="Result">
      <template v-if="result">
        <UploadResult v-bind="result" />
      </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { fileTemplate, updateFile } from "@/api/service/utils";
import { useUploadFile } from "@/utils/file";
import UploadResult from "@/views/admin/components/UploadResult.vue";
import { Message } from "@arco-design/web-vue";
const t = translate("基站管理");
//
const transferTemplateDownload = async () => {
  await fileTemplate("/station/station/shift/xlsx");
  Message.success("Success");
};

const modal = ref(false);
const result = ref();
const uploadFile = async (url: string) => {
  const file = await useUploadFile(".xlsx");
  const { data } = await updateFile(file, url);

  result.value = data.data;

  if (data.code === 200) {
    modal.value = true;
  } else {
    Message.warning(data.msg);
  }
};
</script>

<style lang="scss" scoped>
.upload {
  height: 200px;
  border: 1px dashed #ddd;
  cursor: pointer;
}
</style>
