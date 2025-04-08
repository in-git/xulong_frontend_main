<template>
  <a-card
    class="h-full"
    :bodyStyle="{
      height: '100%'
    }"
  >
    <CommonUpload :showFileList="false" :url="url" @success="success">
      <div class="text-center">
        <div class="text-[2rem]">
          <icon-upload />
        </div>
        <slot></slot>
        <div>
          <a-link class="mt-4" type="link" @click.stop="download">下载模板</a-link>
        </div>
      </div>
    </CommonUpload>
  </a-card>
</template>

<script setup lang="ts">
import { fileTemplate } from "@/api/service/utils";
import { FileItem, Message } from "@arco-design/web-vue";
const emit = defineEmits(["success"]);

const props = defineProps<{
  /* 下载和上传的URL */
  url: string;
}>();

const success = (data: FileItem) => {
  const { msg } = data.response;
  Message.info(msg);
  emit("success", data);
};
const download = () => {
  fileTemplate(props.url);
};
</script>

<style lang="scss" scoped></style>
