<template>
  <div>
    <a-button @click="visible = true">批量上传</a-button>
    <a-modal v-model:visible="visible" :maskClosable="false">
      <a-form :model="libraryForm">
        <a-form-item :label="t['素材类型']" required field="type">
          <a-select v-model="libraryForm.type" :options="typeOptions"> </a-select>
        </a-form-item>

        <a-form-item :label="t['素材尺寸']" field="sizeId" required>
          <a-select v-model="libraryForm.sizeId" :options="sizeOptions"></a-select>
        </a-form-item>
        <a-form-item v-if="libraryForm.type">
          <a-upload
            v-model:fileList="fileList"
            name="file"
            multiple
            :accept="accept()"
            draggable
            :headers="{
              Authorization: getToken()
            }"
            :customRequest="customRequest"
          ></a-upload>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { getToken } from "@/store/modules/user/utils";
import { libraryForm } from "../data/form";
import { typeOptions, sizeOptions } from "../data/options";
import { RequestOption } from "@arco-design/web-vue";
import { checkResource } from "./utils";
const t = translate("素材库");

const fileList = ref();
const url = ref();
const BASE_URL = import.meta.env.VITE_BASEURL;
const visible = ref();
const accept = () => {
  const mime: any = {
    "0": "image/*",
    "1": "video/mp4,video/avi",
    "2": ".ttf, .otf, .woff, .woff2"
  };
  return mime[libraryForm.value.type];
};
const customRequest = (option: RequestOption) => {
  const { onProgress, onError, onSuccess, fileItem, name } = option;
  console.log(fileItem);
  if (fileItem.file) {
    checkResource(fileItem.file);
  }
  return {
    customRequest
  };
};
</script>

<style lang="scss" scoped></style>
