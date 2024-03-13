<template>
  <div class="base-setting p-16">
    <a-form
      :model="form"
      :wrapper-col-props="{
        span: 8
      }"
      :label-col-props="{
        span: 6
      }"
      @submit="submit"
    >
      <a-card :bordered="false" class="mb-12">
        <template #title>
          <div class="text-bold">{{ t["个人配置"] }}</div>
        </template>
        <template #extra>
          <a-button type="outline" html-type="submit">
            {{ tc["保存"] }}
          </a-button>
        </template>
        <a-form-item field="avatar" label="Avatar" :rules="[{ required: true }]">
          <a-avatar :image-url="form.avatar" @click="selectFile"></a-avatar>
          <input v-model="form.avatar" hidden class="absolute" />
        </a-form-item>
        <a-form-item field="nickName" label="No" :rules="[{ required: true }]">
          <a-input v-model="userInfo.storeNo" disabled />
        </a-form-item>
        <a-form-item field="nickName" :label="t['昵称']" :rules="[{ required: true }]">
          <a-input v-model="form.nickName" />
        </a-form-item>

        <!-- <a-form-item field="nickName" :label="t['头像']" :rules="[{ required: true,  }]">
          <a-avatar :image-url="userInfo.avatar" @click="upload"></a-avatar>
        </a-form-item> -->
      </a-card>
    </a-form>
    <FileSelector
      v-model:visible="showFileSelector"
      v-model:selectedList="form.avatar"
      @change="setAvatar"
    />
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { getUserProfile, updateUserProfile } from "@/api/service/user";
import translate from "@/hook/useTranslate";
import { getUserInfo } from "@/store/modules/user/utils";
import { getResult } from "@/utils/form";
import { computed, ref } from "vue";
import FileSelector from "../../components/file-selector/FileSelector.vue";
import { showUserModal } from "../bus";

const showFileSelector = ref(false);
const t = translate("用户管理");
const tc = translate("公共模块");

const selectFile = () => {
  showFileSelector.value = true;
};
const userInfo = computed(() => {
  return getUserInfo();
});

const form = ref({
  userName: "",
  nickName: "",
  avatar: "",
  userId: ""
});

const setAvatar = (library: Library[]) => {
  if (library[0] && library[0].uri) {
    form.value.avatar = library[0].uri;
  }
};
/* Get userInfo */
getUserProfile().then((res) => {
  const { data } = res;
  form.value.userName = data.user.userName;
  form.value.nickName = data.user.nickName;
  form.value.userId = data.user.userId;
  form.value.avatar = data.user.avatar;
});

const submit = async (val: any) => {
  if (val.errors) {
    return;
  }
  const result = await updateUserProfile(form.value);

  if (result.code === 200) {
    getResult(result, null, null);
    showUserModal.value = false;
  }
};
</script>

<style lang="scss" scoped>
.base-setting {
  background-color: #f8f8f8;
  height: 100%;
}
</style>
