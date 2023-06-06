<template>
  <div>
    <a-dropdown :popup-max-height="false">
      <a-button size="mini" type="secondary">
        批量绑定 <IconCaretDown />
      </a-button>
      <template #content>
        <a-doption>
          <a-button @click="downloadMethod" size="mini">下载模板</a-button>
        </a-doption>
        <a-doption>
          <a-button size="mini" @click="upload"><IconUpload /> 上传</a-button>
        </a-doption>
      </template>
    </a-dropdown>
  </div>
</template>

<script setup lang="ts">
import { host } from "@/api/config/http";
import {
  downloadSystemFile,
  downloadTemplate,
  updateFile,
} from "@/api/service/utils";
import { useUploadFile } from "@/utils/file";
import { getResult } from "@/utils/form";
import { Message } from "@arco-design/web-vue";
var props = defineProps<{
  type: string;
  /* 上传的地址 */
  uploadUrl: string;
  /* 下载的地址 */
  downloadMethod: any;
}>();

/**
 * todo:
 *
 * */
const upload = async () => {
  const file = await useUploadFile(".xls,.xlsx");
  const result = await updateFile(file, props.uploadUrl);
  console.log(result);
  getResult(result.data, null, null);
};
</script>

<style lang="scss" scoped></style>
