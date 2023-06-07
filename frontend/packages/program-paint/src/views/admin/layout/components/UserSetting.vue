<template>
  <div>
    <a-modal
      draggable
      v-model:visible="showUserModal"
      title="操作"
      :footer="false"
    >
      <a-form :model="form" size="mini">
        <a-form-item
          field="nickName"
          label="昵称"
          :rules="[{ required: true, message: '' }]"
        >
          <a-input v-model="form.nickName" />
        </a-form-item>
        <!-- <a-form-item
          field="userName"
          label="用户名"
          :rules="[{ required: true, message: '' }]"
        >
          <a-input v-model="form.userName" />
        </a-form-item> -->
        <a-form-item
          field="oldPassword"
          label="旧密码"
          :rules="[{ message: '', minLength: 6, maxLength: 16 }]"
        >
          <a-input-password v-model="form.oldPassword" />
        </a-form-item>
        <a-form-item
          field="newPassword"
          label="新密码"
          :rules="[
            { required: false, message: '', minLength: 4, maxLength: 16 },
          ]"
        >
          <a-input-password v-model="form.newPassword" />
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit" @click="submit"> 保存 </a-button>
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
const submit = async () => {
  const modifyUserinfo = await updateUserProfile(form.value);

  await updateUserPwd(form.value.oldPassword, form.value.newPassword);
  getResult(modifyUserinfo, null, null);
  showUserModal.value = false;
};
</script>

<style lang="scss" scoped></style>
