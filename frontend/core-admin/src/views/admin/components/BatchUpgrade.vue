<template>
  <div>
    <a-button @click="download"> 下载模版 </a-button>
    <a-button @click="upload"> {{ uploadText }} </a-button>
  </div>
</template>

<script setup lang="ts">
import { fileTemplate, updateFile } from "@/api/service/utils";
import { useUploadFile } from "@/utils/file";
import { Message } from "@arco-design/web-vue";

const props = defineProps<{
  downloadLink: string;
  uploadLink: string;
  uploadText: string;
  uploadType: number | string;
  downloadType?: number | string;
}>();

const upload = async () => {
  const file = await useUploadFile(".xls,.xlsx");
  const { data } = await updateFile(file, props.uploadLink, `${props.uploadType}`);
  if (data.code === 200) {
    const { msg } = data;
    Message.info(`${msg}`);
  } else {
    Message.warning(data.msg);
  }
};

const download = async () => {
  await fileTemplate(props.downloadLink, {
    type: props.downloadType
  });
  Message.success("success");
};
</script>

<style lang="scss" scoped></style>
