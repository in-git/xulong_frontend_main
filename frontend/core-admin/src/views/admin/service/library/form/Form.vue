<template>
  <div v-if="libraryForm" class="form">
    <a-form :model="libraryForm" layout="vertical" @submit-success="submit">
      <a-form-item label="类型" required field="type">
        <a-select v-model="libraryForm.type" :options="typeOptions"> </a-select>
      </a-form-item>
      <a-form-item label="素材" required field="uri">
        <a-upload
          v-model:file-list="fileList"
          :auto-upload="false"
          draggable
          :limit="1"
          :accept="accept()"
          @change="setUri"
        ></a-upload>
        <!-- <input v-model="libraryForm.uri" /> -->
      </a-form-item>
      <a-form-item label="文件名" required field="name">
        <a-input v-model="libraryForm.name"></a-input>
      </a-form-item>
      <a-form-item label="是否共享" required field="share">
        <a-radio-group v-model="libraryForm.share" :options="isList"></a-radio-group>
      </a-form-item>
      <a-form-item label="尺寸ID" field="sizeId" required>
        <a-select v-model="libraryForm.sizeId" :options="librarySizeData"></a-select>
      </a-form-item>

      <a-form-item label="存储地点" required field="oss">
        <a-radio-group v-model="libraryForm.oss" :options="storeOptions"></a-radio-group>
      </a-form-item>

      <a-button type="primary" html-type="submit" :loading="loading">Save</a-button>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { createLibrary, updateLibrary } from "@/api/service/library/library";
import { ossUpload } from "@/api/service/utils";
import { isList } from "@/data/system/selection";
import { FileItem, Message } from "@arco-design/web-vue";
import { ref } from "vue";
import { listLibrary } from "../data/curd";
import { libraryForm, resetLibraryForm, showLibraryForm } from "../data/form";
import { storeOptions, typeOptions } from "../data/options";
import { librarySizeData } from "../data/table";

const loading = ref(false);
const fileList = ref<FileItem[]>([]);

const accept = () => {
  const mime: any = {
    "0": "image/*",
    "1": "video/*",
    "2": ".ttf, .otf, .woff, .woff2"
  };
  return mime[libraryForm.value.type];
};
const setUri = () => {
  if (fileList.value.length === 1) {
    const file = fileList.value[0];
    libraryForm.value.uri = file.name || "";
  }
};

const submit = async () => {
  const file = fileList.value[0];
  loading.value = true;
  libraryForm.value.uri = "";
  if (libraryForm.value.resId) {
    const { msg } = await updateLibrary(libraryForm.value);
    Message.success(msg);
  } else {
    if (!file.file) return;
    const { url } = await ossUpload(file.file, "/upload/common/");
    libraryForm.value.uri = url;

    libraryForm.value.bytes = file.file?.size || 0;

    const { msg } = await createLibrary(libraryForm.value);

    await listLibrary();
    resetLibraryForm();
    Message.success(msg);
    fileList.value = [];
  }
  showLibraryForm.value = !showLibraryForm.value;
  loading.value = false;
};
</script>

<style lang="scss" scoped></style>
