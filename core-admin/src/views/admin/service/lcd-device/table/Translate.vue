<template>
  <div>
    <a-popover position="bottom" trigger="click">
      <a-button>转移</a-button>
      <template #content>
        <div>
          <a-card title="选择门店">
            <StoreSelector v-model="stores" :multiple="false"></StoreSelector>
            <a-divider>
              <div class="text-gray-400 text-[12px] flex items-center gap-2 text-nowrap">
                将选中的设备转移到该门店-
                <span class="text-green-600 font-bold text-[1rem]">{{ keys.length }}</span>
              </div>
            </a-divider>
            <div class="text-center">
              <a-button
                type="primary"
                :disabled="stores.length === 0 || keys.length === 0"
                @click="confirm"
              >
                确定
              </a-button>
            </div>
          </a-card>
        </div>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import { mediaShift } from "@/api/service/lcd-device/lcd-device";
import { keys } from "../data/table";
import { resp } from "@/utils/form";

const stores = ref<string[]>([]);

const confirm = () => {
  const store = stores.value.at(0);
  if (!store) return;
  resp(mediaShift, {
    list: keys.value,
    to: store
  });
};
</script>

<style lang="scss" scoped></style>
