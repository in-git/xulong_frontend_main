<template>
  <div>
    <a-popover position="bottom" trigger="click">
      <a-button>整店迁移</a-button>
      <template #content>
        <StoreTranslate v-model:from="from" v-model:to="to"></StoreTranslate>
        <div class="mt-8 text-right">
          <a-button :disabled="!from[0] || !to[0]" type="primary" @click="confirm">确定</a-button>
        </div>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import { shiftByStore } from "@/api/service/lcd-device/lcd-device";
import { resp } from "@/utils/form";

const from = ref<string[]>([]);
const to = ref<string[]>([]);

const confirm = () => {
  resp(shiftByStore, from.value[0], to.value[0]);
};
</script>

<style lang="scss" scoped></style>
