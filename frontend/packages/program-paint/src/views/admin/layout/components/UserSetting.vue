<template>
  <div>
    <a-modal v-model:visible="showUser">
      <a-form :model="form">
        <a-form-item
          field="username"
          :label="t['用户名']"
          :rules="[{ required: true, message: '' }]"
        >
          <a-input v-model="form.username" />
        </a-form-item>
        <a-form-item
          field="password"
          :label="t['密码']"
          :rules="[{ required: true, message: '' }]"
        >
          <a-input v-model="form.username" />
        </a-form-item>
        <a-button html-type='submit' @click="submit" ></a-button>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { ref } from "vue";
import { showUser } from './bus';
const t = translate("用户设置");
const form = ref({
  username: "",
  password: "",
});

/**
 * todo:
 *
 * */
const submit = ()=>{

}
</script>

<style lang="scss" scoped></style>
