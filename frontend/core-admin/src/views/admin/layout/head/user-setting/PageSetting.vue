<template>
  <div>
    <a-form
      :model="form"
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
          <a-input
            v-model="form.title"
            :max-length="16"
            show-word-limit
            :placeholder="t['请输入页面标题']"
          />
        </a-form-item>

        <a-form-item field="logo" label="LOGO">
          <div class="upload" @click.self.stop="showFileSelector = true">
            <a-upload v-if="!form.logo" class="w-100" draggable></a-upload>
            <a-image v-else :src="form.logo" width="200"> </a-image>
          </div>
        </a-form-item>

        <a-row>
          <a-col :span="12" :offset="6">
            <a-button type="primary" long html-type="submit">
              {{ tc["保存"] }}
            </a-button>
          </a-col>
        </a-row>
      </a-card>
    </a-form>

    <FileSelector
      v-model:visible="showFileSelector"
      v-model:selectedList="form.logo"
      @change="setAvatar"
    />
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { updateDetails } from "@/api/service/store/store";
import translate from "@/hook/useTranslate";
import { getResult } from "@/utils/form";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import { onMounted, onUnmounted, ref } from "vue";
import { pageSetting } from "../../data";
import { showUserModal } from "./bus";

const showFileSelector = ref();
const t = translate("用户管理");
const tc = translate("公共模块");

const form = ref({
  title: "",
  logo: ""
});
const submit = async () => {
  const result = await updateDetails(form.value);
  getResult(result, null, null);
  document.title = form.value.title;
  showUserModal.value = false;
  pageSetting.value.title = form.value.title;
  pageSetting.value.logo = form.value.logo;
};
const setAvatar = (library: Library[]) => {
  if (library[0] && library[0].uri) {
    form.value.logo = library[0].uri;
  }
};
onMounted(async () => {
  const { logo, title } = pageSetting.value;
  form.value.logo = logo;
  form.value.title = title;
});
onUnmounted(() => {
  window.onmousedown = null;
});
</script>

<style lang="scss" scoped>
.page-setting {
  background-color: #f8f8f8;
}
.upload {
  padding: 0 12px;
  * {
    pointer-events: none;
  }
}
</style>
./bus
