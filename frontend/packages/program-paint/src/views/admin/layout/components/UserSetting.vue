<template>
  <div>
    <a-modal
      draggable
      v-model:visible="showUserModal"
      :title="tc['操作']"
      :footer="false"
    >
      <a-form :model="form" size="mini" @submit="submit">
        <a-form-item
          field="nickName"
          :label="t['昵称']"
          :rules="[{ required: true, message: '' }]"
        >
          <a-input v-model="form.nickName" />
        </a-form-item>

        <a-form-item
          field="oldPassword"
          :label="t['旧密码']"
          :rules="[{ message: '6-16', minLength: 6, maxLength: 16 }]"
        >
          <a-input-password v-model="form.oldPassword" />
        </a-form-item>

        <a-form-item
          field="newPassword"
          :label="t['新密码']"
          :rules="[
            { required: false, message: '6-16', minLength: 6, maxLength: 16 },
          ]"
        >
          <a-input-password v-model="form.newPassword" />
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit">
            {{ tc["保存"] }}
          </a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { showUserModal } from "./bus";
import {
  getUserProfile,
  updateUserProfile,
  updateUserPwd,
} from "@/api/service/user";
import { getResult } from "@/utils/form";
import translate from "@/hook/useTranslate";

const t = translate("用户管理");
const tc = translate("公共模块");

const form = ref({
  userName: "",
  oldPassword: "",
  nickName: "",
  newPassword: "",
  userId: "",
});
/* Get userinfo */
getUserProfile().then((res) => {
  const { data } = res;
  form.value.userName = data.user.userName;
  form.value.nickName = data.user.nickName;
  form.value.userId = data.user.userId;
});
/**
 * todo:
 *
 * */
const submit = async (val: any) => {
  if (val.errors) {
    return;
  }
  const modifyUserinfo = await updateUserProfile(form.value);
  const result = await updateUserPwd(
    form.value.oldPassword,
    form.value.newPassword
  );
  if (result.code === 200) {
    getResult(modifyUserinfo, null, null);
    showUserModal.value = false;
  }
};
</script>

<style lang="scss" scoped></style>
