<template>
  <div>
    <a-tabs>
      <a-tab-pane key="file" :title="tc['批量迁移']">
        <div
          class="upload flex justify-center items-center flex-col"
          @click="uploadFile(upload.migration)"
        >
          <div class="flex justify-center items-center flex-col gap-3">
            <IconPlus class="text-[32px]" />
            <div>{{ tc["批量迁移"] }}</div>
            <div>
              <a-link type="text" class="text-[12px]" @click.stop="downloadMigrationFile">
                {{ tc["批量迁移模板"] }}
                <IconDownload />
              </a-link>
            </div>
          </div>
        </div>
      </a-tab-pane>
      <a-tab-pane key="allocate" :title="tc['入库']" :disabled="!userInfo.$state.user.admin">
        <div
          class="upload flex justify-center items-center flex-col gap-3"
          @click="uploadFile(upload.storage)"
        >
          <IconPlus class="text-[32px]" />
          <div>{{ tc["入库"] }}</div>
          <div>
            <a-link type="text" class="text-[12px]" @click.stop="fileTemplate(download.storage)">
              {{ tc["入库模板"] }}
              <IconDownload />
            </a-link>
          </div>
        </div>
      </a-tab-pane>
    </a-tabs>

    <a-modal v-model:visible="modal" :title="tc['结果']" :footer="false">
      <template v-if="result">
        <UploadResult v-bind="result" />
      </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { fileTemplate, updateFile } from "@/api/service/utils";

import { userStore } from "@/store/modules/user/user";
import { useUploadFile } from "@/utils/file";
import UploadResult from "@/components/bulkOperation/UploadResult.vue";
import { Message } from "@arco-design/web-vue";

const tc = translate("公共模块");

const userInfo = userStore();
type Props = {
  upload: {
    /* 上传文件：转移 */
    migration: string;
    /* 上传文件：入库 */
    storage: string;
  };
  download: {
    /* 下载文件：迁移模板 */
    migration: string;
    /* 下载文件：入库模板 */
    storage: string;
  };
};
const props = defineProps<Props>();

/* 下载迁移模板 */
const downloadMigrationFile = async () => {
  await fileTemplate(props.download.migration);
};

const modal = ref(false);
const result = ref();
const uploadFile = async (url: string) => {
  const file = await useUploadFile(".xlsx");
  const { data } = await updateFile(file, url);
  if (data.code === 200) {
    modal.value = true;
  } else {
    Message.warning(data.msg);
    return;
  }
  result.value = data.data;
};
</script>

<style lang="scss" scoped>
.upload {
  height: 200px;
  border: 1px dashed #ddd;
  cursor: pointer;
}
</style>
