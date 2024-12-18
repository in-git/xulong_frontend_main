<template>
  <div>
    <a-upload
      v-model:fileList="fileList"
      :name="name"
      :multiple="multiple"
      :draggable="draggable"
      :action="`${BASE_URL}${url}`"
      @drop="handleDrop"
      :directory="directory"
      @success="success"
      :accept="accept"
      :headers="{
        Authorization: getToken()
      }"
    >
      <template #upload-button>
        <div class="w-[300px] text-center">
          <slot>
            <div>{{tc['文件上传']}}</div>
            <div class="text-[2rem]">
              <icon-upload />
            </div>
          </slot>

          <div class="flex justify-between">
            <div>{{tc['允许拖拽上传']}}</div>
            <a-checkbox disabled :defaultChecked="draggable" />
          </div>
          <div class="flex justify-between">
            <span>{{tc['允许多文件']}}</span>
            <a-checkbox disabled :defaultChecked="multiple" />
          </div>
          <div class="flex justify-between">
            <span>{{tc['允许上传文件夹']}}</span>
            <a-checkbox disabled :value="directory" :defaultChecked="directory" />
          </div>
        </div>
      </template>
    </a-upload>
  </div>
</template>
<script lang="ts" setup>
import { getToken } from "@/store/modules/user/utils";
import { FileItem } from "@arco-design/web-vue";

const fileList = ref([]);

const emit = defineEmits(["success"]);
const BASE_URL = import.meta.env.VITE_BASEURL;

const uploadURL = `/v2/sys/api/upload`;

const tc= translate("公共模块")

withDefaults(
  defineProps<{
    url?: string;
    accept?: string;
    name?: string;
    directory?: boolean;
    draggable?: boolean;
    multiple?: boolean;
  }>(),
  {
    url: uploadURL,
    name: "file",
    draggable: true
  }
);
const success = (fileItem: FileItem) => {
  emit("success", fileItem);
};
function handleDrop(e: DragEvent) {
  console.log(e);
}
</script>
