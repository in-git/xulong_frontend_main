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
      <a-form-item field="nickName" :label="t['昵称']" :rules="[{ required: true }]">
        <div class="flex">
          <a-input v-model="form.nickName"> </a-input>
          <div>
            <a-button long html-type="submit">
              {{ tc["保存"] }}
            </a-button>
          </div>
        </div>
      </a-form-item>

      <a-row>
        <a-col :span="12" :offset="6"> </a-col>
      </a-row>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { getUserProfile, updateUserProfile } from "@/api/service/user";
import translate from "@/hook/useTranslate";
import { getResult } from "@/utils/form";
import { onMounted, ref } from "vue";
import { getToken } from "@/store/modules/user/utils";
import { showUserModal } from "./bus";

const t = translate("用户管理");
const tc = translate("公共模块");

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
    });
  }
});

const submit = async () => {
  const result = await updateUserProfile(form.value);
  if (result.code === 200) {
    getResult(result, null, null);
    showUserModal.value = false;
  }
};
</script>

<style lang="scss" scoped></style>
