<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item :label="t['设备ID']" :disabled="disabled">
          <a-input v-model="form.mediaId" :max-length="16" allow-clear></a-input>
        </a-form-item>
        <a-form-item :label="t['区域']">
          <a-input v-model="form.location" allow-clear></a-input>
        </a-form-item>
        <a-form-item :label="t['MAC地址']" :disabled="disabled">
          <a-input v-model="form.mac" allow-clear></a-input>
        </a-form-item>
        <!-- <a-form-item :label="t['尺寸选择']" :disabled="disabled">
          <a-select
            v-model="form.resolutionId"
            allow-clear
            :options="librarySizeOptions"
          ></a-select>
          {{ form.resolutionId }}
        </a-form-item> -->
        <a-button :loading="loading" long type="primary" html-type="submit">
          {{ t["确定"] }}
        </a-button>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { createMedia, updateMedia } from "@/api/service/lcd-device/lcd-device";
import translate from "@/hook/useTranslate";
import { userStore } from "@/store/modules/user/user";
import { resp } from "@/utils/form";
import { computed, onMounted, ref } from "vue";
import { getTagSize, list } from "../data/curd";
import { form, resetForm, showForm } from "../data/form";
import { librarySizeOptions } from "../data/table";

const t = translate("LCD设备");
const userInfo = userStore();

const disabled = computed(() => {
  return !userInfo.$state.user.admin;
});
const loading = ref(false);
const submit = async () => {
  loading.value = true;
  if (form.value.deptId) {
    await resp(updateMedia, form.value);
  } else {
    await resp(createMedia, form.value);
  }
  loading.value = false;
  list();
  resetForm();
  showForm.value = false;
};

onMounted(() => {
  getTagSize();
});
</script>

<style lang="scss" scoped></style>
