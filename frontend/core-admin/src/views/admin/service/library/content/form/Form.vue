<template>
  <div>
    <a-card class="mb-12" :bordered="false">
      <a-button type="text" @click="showLibraryForm = true">返回</a-button>
    </a-card>
    <a-card :bordered="false">
      <a-form
        :model="libraryForm"
        :wrapper-col-props="{
          span: 8
        }"
        :label-col-props="{
          span: 4
        }"
        @submit-success="submit"
      >
        <a-form-item label="File" required field="uri">
          <a-upload
            v-if="!libraryForm.uri"
            v-model:file-list="fileList"
            :auto-upload="false"
            draggable
            :limit="1"
            :image-preview="true"
            :accept="accept()"
            @change="fileChange"
          ></a-upload>

          <div v-else class="preview flex-1 relative">
            <img :src="libraryForm.uri" width="100" />
            <div class="absolute">
              <a-button type="primary" status="danger" @click="clear">
                <IconDelete />
              </a-button>
            </div>
          </div>
        </a-form-item>

        <a-form-item label="Name" required field="name">
          <a-input v-model="libraryForm.name"></a-input>
        </a-form-item>
        <a-form-item label="Size" field="sizeId">
          <a-select v-model="libraryForm.sizeId" :options="sizeOptions" disabled></a-select>
        </a-form-item>

        <a-form-item label="Type" required field="type">
          <a-select v-model="libraryForm.type" :options="typeOptions"> </a-select>
        </a-form-item>
        <a-form-item label="Position" required field="oss">
          <a-radio-group v-model="libraryForm.oss" :options="storeOptions"></a-radio-group>
        </a-form-item>

        <a-row>
          <a-col :span="8" :offset="4">
            <a-button type="primary" html-type="submit" :loading="loading">Save</a-button>
          </a-col>
        </a-row>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { createLibrary, updateLibrary } from "@/api/service/library/library";
import { ossUpload } from "@/api/service/utils";
import { Message } from "@arco-design/web-vue";
import { useEventBus } from "@vueuse/core";
import { onMounted, ref } from "vue";
import { currentLibrarySize, sizeList } from "../../sidebar/data";
import { typeOptions } from "../data";
import { fileList, libraryForm, showLibraryForm, storeOptions } from "./data";

const bus = useEventBus("library");
const loading = ref(false);
const fileChange = () => {
  libraryForm.value.uri = fileList.value[0]?.url || "empty";
};
onMounted(() => {
  libraryForm.value.sizeId = `${currentLibrarySize.value?.sizeId}`;
});

const clear = () => {
  libraryForm.value.uri = "";
  fileList.value = [];
};
const accept = () => {
  const mime: any = {
    "0": "image/*",
    "1": "video/*",
    "2": ".ttf, .otf, .woff, .woff2"
  };
  return mime[libraryForm.value.type];
};
const submit = async () => {
  const file = fileList.value[0];
  loading.value = true;

  if (libraryForm.value.resId) {
    const { msg } = await updateLibrary(libraryForm.value);
    Message.success(msg);
  } else {
    if (!file.file) return;
    const { url } = await ossUpload(file.file, "/upload/common/");
    libraryForm.value.uri = url;

    libraryForm.value.bytes = file.file?.size || 0;

    const { msg } = await createLibrary(libraryForm.value);
    Message.success(msg);
  }
  showLibraryForm.value = !showLibraryForm.value;
  bus.emit();
  loading.value = false;
};

const sizeOptions = sizeList.value.map((e) => {
  return {
    label: e.sizeDesc,
    value: e.sizeId
  };
});
</script>

<style lang="scss" scoped>
.file-upload {
  width: 100%;
  height: 180px;
  background: var(--color-fill-1);
  border: 1px dashed #ddd;
  .upload {
    width: 100%;
    background-color: none;
    height: fit-content;
  }
  input {
    opacity: 0;
    position: absolute;
  }
}
.preview {
  background: var(--color-fill-1);
  padding: 12px;
  width: 100%;
  border: 1px dashed #ddd;
  .absolute {
    top: 0;
    right: 0;
  }
}
</style>
