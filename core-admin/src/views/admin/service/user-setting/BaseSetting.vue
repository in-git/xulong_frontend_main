<template>
  <div>
    <div class="flex gap-2">
      <a-card class="flex-1">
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
          <a-form-item field="nickName" :label="t['昵称']" :rules="[{ required: true }]">
            <a-input v-model="form.nickName"> </a-input>
            <a-button html-type="submit">
              {{ tc["保存"] }}
            </a-button>
          </a-form-item>
        </a-form>
      </a-card>
      <a-card class="flex-1" title="门店对接信息">
        <template #extra>
          <a-button @click="getSassInfo">
            {{ tc["查询"] }}
          </a-button>
        </template>
        <div class="flex flex-col gap-2">
          <div>uid: {{ saasData.uid }}</div>
          <div>key: {{ saasData.key }}</div>
          <div>sid: {{ saasData.sid }}</div>
        </div>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getUserProfile, updateUserProfile } from "@/api/service/user";

import { getResult } from "@/utils/form";

import { getToken } from "@/store/modules/user/utils";
import { showUserModal } from "./bus";
import { saasInfo } from "@/api/service/user/user";
import { userStore } from "@/store/modules/user/user";

const t = translate("用户管理");
const tc = translate("公共模块");

const store = userStore();
const saasData = ref({
  uid: "",
  key: "",
  sid: ""
});
const getSassInfo = async () => {
  const data = await saasInfo();
  saasData.value = data.data;
};
const form = ref({
  userName: "",
  nickName: "",
  avatar: "",
  userId: ""
});

onMounted(() => {
  if (getToken()) {
    /* Get userInfo */
    getUserProfile().then((res) => {
      const { data } = res;
      form.value.userName = data.user.userName;
      form.value.nickName = data.user.nickName;
      form.value.userId = data.user.userId;
      form.value.avatar = data.user.avatar;
      store.$state.user = data.user;
    });
  }
});

const submit = async () => {
  const result = await updateUserProfile(form.value);
  if (result.code === 200) {
    getResult(result, null, null);
    showUserModal.value = false;
    getUserProfile();
  }
};
</script>

<style lang="scss" scoped></style>
