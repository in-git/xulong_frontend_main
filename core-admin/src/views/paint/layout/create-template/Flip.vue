<template>
  <a-card title="选择方向" class="mt-4">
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
import { ref } from "vue";

const emit = defineEmits(["change"]);
const active = ref(0);

const data = [
  {
    flipX: false,
    flipY: false,
    rotate: 0
  },
  {
    flipX: true,
    flipY: true,
    rotate: 90
  },
  {
    flipX: false,
    flipY: true,
    rotate: 180
  },
  {
    flipX: true,
    flipY: false,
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
