<template>
  <div>
    <a-form
      :model="userForm"
      :auto-label-width="true"
      layout="vertical"
      size="medium"
      @submit-success="submit"
    >
      <a-form-item
        :rules="{ required: true, message: tc['校验失败'] }"
        field="nickName"
        :label="t['昵称']"
      >
        <a-input v-model="userForm.nickName" />
      </a-form-item>
      <a-form-item
        :rules="{ required: true, message: tc['校验失败'] }"
        field="userName"
        :label="t['用户名']"
      >
        <a-input v-model="userForm.userName" />
      </a-form-item>
      <a-form-item :rules="{ message: tc['校验失败'] }" field="telephone" :label="t['手机号']">
        <a-input v-model="userForm.telephone" />
      </a-form-item>
      <a-form-item
        :rules="{ required: true, message: tc['校验失败'] }"
        field="password"
        :label="t['密码']"
      >
        <a-input-password v-model="userForm.password" />
      </a-form-item>

      <a-form-item field="roleIds" :label="t['角色']">
        <a-select
          v-model="userData.roleIds"
          multiple
          :options="userData.roles"
          :field-names="{ label: 'roleName', value: 'roleId' }"
        ></a-select>
      </a-form-item>

      <a-form-item>
        <div class="flex w-100">
          <a-button type="primary" html-type="submit">{{ t["保存"] }}</a-button>
        </div>
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { addUser, updateUser } from "@/api/service/user/user";
import translate from "@/hook/useTranslate";
import { resp } from "@/utils/form";
import { ref } from "vue";
import { fetchListUser } from "../data/curd";
import { showForm, userData, userForm } from "../data/form";

const tc = translate("公共模块");
const t = translate("用户管理");
const tr = translate("角色管理");
const loading = ref(false);

const submit = async () => {
  loading.value = true;
  userForm.value.roleIds = userData.value.roleIds;
  if (userData.value.user?.userId) {
    await resp(updateUser, userForm.value);
  } else {
    await resp(addUser, userForm.value);
  }
  loading.value = false;
  await fetchListUser();
  showForm.value = false;
};
</script>

<style lang="scss" scoped></style>
