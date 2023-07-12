<template>
  <div class="page-setting p-16">
    <a-form
      :model="form"
      size="mini"
      @submit="submit"
      :wrapper-col-props="{
        span: 8,
        offset: 12,
      }"
      :label-col-props="{
        span: 4,
      }"
    >
      <a-card :bordered="false">
        <template #title>
          <div class="text-bold">基本设置</div>
        </template>
        <template #extra>
          <a-button size="mini" type="outline" html-type="submit">
            保存
          </a-button>
        </template>

        <a-form-item
          field="title"
          label="网页标题"
          :rules="[{ message: '2-16', minLength: 2, maxLength: 16 }]"
        >
          <a-input v-model="form.title" placeholder="请输入页面标题" />
        </a-form-item>

        <a-form-item
          field="logo"
          label="LOGO"
          :rules="[{ message: '2-16', minLength: 2, maxLength: 16 }]"
        >
          <a-image :src="form.logo"> </a-image>
        </a-form-item>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { getUserInfo } from "@/store/modules/user/utils";
import { onMounted, ref } from "vue";
const t = translate("用户管理");
const tc = translate("公共模块");

const form = ref({
  title: "",
  logo: "",
});
onMounted(() => {
  const userInfo = getUserInfo();
});
const submit = async (val: any) => {
  if (val.errors) {
    return;
  }
};
</script>

<style lang="scss" scoped>
.page-setting {
  background-color: #f8f8f8;
}
</style>
