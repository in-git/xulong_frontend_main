<template>
  <div>
    <a-modal v-model:visible="visible" :footer="false" title="">
      <a-form-item>
        <a-date-picker v-model="time" show-time> </a-date-picker>
        <a-button type="primary" :disabled="!time" @click="confirm"> {{ tc["确定"] }} </a-button>
      </a-form-item>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { mediaLink } from "@/api/service/lcd-device/lcd-device";

import { resp } from "@/utils/form";
import translate from "@/hook/useTranslate";
import { keys } from "../data/table";

const tc = translate("公共模块");

const visible = defineModel<boolean>();
const time = ref();
const confirm = async () => {
  await resp(mediaLink, {
    datetime: time.value,
    mediaIds: keys.value
  });
  time.value = "";
  visible.value = false;
};
</script>

<style lang="scss" scoped></style>
