<template>
  <div>
    <div class="mb-2">
      <a-input-number v-model="lightConfig.times" :placeholder="t['次数']">
        <template #prefix>
          <div>{{ t["次数"] }}</div>
        </template>
      </a-input-number>
    </div>
    <div>
      <a-select v-model="lightConfig.color" :options="lightColor" :placeholder="t['颜色']">
        <template #prefix>
          <div>{{ t["颜色"] }}</div>
        </template>
      </a-select>
    </div>
  </div>
</template>

<script setup lang="ts">
import { lightColor } from "@/data/system/selection";

const t = translate("价签管理");
const lightConfig = ref({
  times: 1,
  color: "1"
});
const props = defineProps<{
  config: {
    times: number;
    color: string;
  };
}>();
</script>

<style lang="scss" scoped></style>
