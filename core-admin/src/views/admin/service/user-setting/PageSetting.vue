<template>
  <div>
    <a-form
      :model="pageForm"
      :wrapper-col-props="{
        span: 12
      }"
      :label-col-props="{
        span: 6
      }"
      @submit-success="submit"
    >
      <a-card :bordered="false">
        <a-form-item
          field="title"
          :label="t['网页标题']"
          :rules="[{ message: '2-16', minLength: 2, maxLength: 16 }]"
        >
          <div>
            <a-input
              v-model="pageForm.title"
              :max-length="16"
              show-word-limit
              :placeholder="t['请输入页面标题']"
            />
          </div>
        </a-form-item>

        <a-form-item field="logo" :label="t['主题']">
          <div>
            <a-radio-group
              v-model="pageForm.theme"
              :options="translateOptions(themeOptions, '用户管理')"
            ></a-radio-group>
          </div>
        </a-form-item>

        <a-form-item field="logo" label="LOGO">
          <div class="upload" @click.self.stop="showFileSelector = true">
            <a-upload v-if="!pageForm.logo" class="update-component" draggable> </a-upload>
            <a-image v-else :src="pageForm.logo" width="200"> </a-image>
          </div>
        </a-form-item>

        <a-row>
          <a-col :span="2" :offset="6">
            <a-button type="primary" long html-type="submit">
              {{ tc["保存"] }}
            </a-button>
          </a-col>
        </a-row>
      </a-card>
    </a-form>

    <FileSelector
      v-model:visible="showFileSelector"
      v-model:selectedList="pageForm.logo"
      @change="setAvatar"
    />
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { updateDetails } from "@/api/service/store/store";
import translate from "@/hook/useTranslate";
import { translateOptions } from "@/utils/form";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import { Message } from "@arco-design/web-vue";
import { ref } from "vue";
import { pageForm, showUserModal, themeOptions } from "./bus";

const showFileSelector = ref();
const t = translate("用户管理");
const tc = translate("公共模块");

const submit = async () => {
  const result = await updateDetails(pageForm.value);
  Message.success(result.msg);
  document.title = pageForm.value.title;
  showUserModal.value = false;
};

const setAvatar = (library: Library[]) => {
  if (library[0] && library[0].uri) {
    pageForm.value.logo = library[0].uri;
  }
};
</script>

<style lang="scss" scoped>
.upload {
  padding: 0 12px;
  * {
    pointer-events: none;
  }
}
</style>
