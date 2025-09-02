<template>
  <div>
    <a-dropdown>
      <a-button>{{ tc["导出"] }}</a-button>
      <template #content>
        <a-doption v-for="item in reissueTimeList" @click="change(item)">
          {{ t[item.label] }}
        </a-doption>
      </template>
    </a-dropdown>
  </div>
</template>

<script setup lang="ts">
import { ITimeList, reissueTimeList } from "@/data/options/selection";
const emit = defineEmits(["change"]);
const tc = translate("公共模块");
const t = translate("下发队列");
const change = (value: ITimeList) => {
  emit("change", value);
};
</script>

<style lang="scss" scoped></style>
