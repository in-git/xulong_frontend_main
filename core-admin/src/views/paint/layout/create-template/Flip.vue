<template>
  <a-card class="mt-4" :title="t['翻转']" :body-style="{ padding: '12px' }">
    <div class="flex gc-4 justify-between">
      <div
        v-for="(item, key) in data"
        :key="key"
        class="square flex flex-s"
        :class="{ active: key === active }"
        :style="{ transform: `rotate(${item.rotate}deg)` }"
        @click="setActive(item, key)"
      >
        A
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { ref } from "vue";

const t = translate("模板模块");
const emit = defineEmits(["change"]);
const active = ref(0);

const data = [
  {
    flipX: false,
    swap: false,
    rotate: 0
  },
  {
    flipX: true,
    swap: true,
    rotate: 90
  },
  {
    flipX: true,
    swap: false,
    rotate: 180
  },
  {
    flipX: false,
    swap: true,
    rotate: -90
  }
];
const setActive = (item: any, i: number) => {
  active.value = i;
  emit("change", item);
};
</script>

<style lang="scss" scoped>
.square {
  height: 32px;
  width: 32px;
  border: 1px solid #ddd;
  cursor: pointer;
}
.active {
  border: 1px solid var(--primary);
}
</style>
