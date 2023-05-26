<template>
  <div>
    <a-dropdown :popup-max-height="false">
      <a-button size="mini" type="secondary">
        批量绑定 <IconCaretDown />
      </a-button>
      <template #content>
        <a-doption>
          <a-button @click="download" size="mini">下载模板</a-button>
        </a-doption>
        <a-doption>
          <a-upload
            :action="`/v2/sys/api/upload/${type}`"
            accept=".xls,application/vnd.ms-excel"
          >
            <template #upload-button>
              <a-button size="mini"><IconUpload /> 上传</a-button>
            </template>
          </a-upload>
        </a-doption>
      </template>
    </a-dropdown>
  </div>
</template>

<script setup lang="ts">
import { downloadSystemFile, downloadTemplate } from "@/api/service/utils";
var props = defineProps<{
  type: string;
}>();
const download = () => {
  downloadTemplate({ type: props.type }).then((res) => {
    downloadSystemFile(res.msg);
  });
};
</script>

<style lang="scss" scoped></style>
