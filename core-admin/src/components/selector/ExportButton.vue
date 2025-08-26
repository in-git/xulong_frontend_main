<template>
  <div>
    <a-dropdown>
      <a-button>{{ tc["导出"] }}</a-button>
      <template #content>
        <a-doption v-for="item in reissueTimeList" @click="change(item.value)">{{
          item.label
        }}</a-doption>
      </template>
    </a-dropdown>
  </div>
</template>

<script setup lang="ts">
import { ITime, reissueTimeList } from "@/data/options/selection";
const emit = defineEmits(["change"]);
const tc = translate("公共模块");
const change = (value: ITime) => {
  emit("change", value);
};
</script>

<style lang="scss" scoped></style>
