<template>
  <a-card>
    <a-form :model="form" auto-label-width @submit-success="submit">
      <a-form-item field="oldPassword" :label="t['旧密码']" :rules="rules">
        <div class="w-[200px]">
          <a-input-password v-model="form.oldPassword" />
        </div>
      </a-form-item>

      <a-form-item field="newPassword" :label="t['新密码']" :rules="rules">
        <div class="w-[200px]">
          <a-input-password v-model="form.newPassword" />
        </div>
      </a-form-item>
      <div>
        <a-button type="primary" html-type="submit">
          {{ tc["保存"] }}
        </a-button>
      </div>
    </a-form>
  </a-card>
</template>

<script setup lang="ts">
import { updateUserPwd } from "@/api/service/user";

import { showUserModal } from "./bus";

const t = translate("用户管理");
const tc = translate("公共模块");
const rules = [{ message: "6-16", minLength: 6, maxLength: 16, required: true }];
const form = ref({
  oldPassword: "",
  newPassword: ""
});

const submit = async () => {
  const result = await updateUserPwd(form.value.oldPassword, form.value.newPassword);
  if (result.code === 200) {
    showUserModal.value = false;
  }
};
</script>

<style lang="scss" scoped>
.password-setting {
  background-color: #f8f8f8;
}
</style>
