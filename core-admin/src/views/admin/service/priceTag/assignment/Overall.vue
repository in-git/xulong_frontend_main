<template>
  <div class="overall flex gap-2 flex-col">
    <div class="flex justify-between items-center head">
      <span>{{ t["门店列表"] }} 【{{ storeList.length }}】</span>
      <a-button type="primary" :disabled="!targetId || !sourceId" @click="confirm"
        >{{ tc["确定"] }}
      </a-button>
    </div>
    <StoreTranslate v-model:from="sourceId" v-model:to="targetId" />
  </div>
</template>

<script setup lang="ts">
import { transportAll } from "@/api/service/priceTag/priceTag";
import StoreTranslate from "@/components/selector/StoreTranslate.vue";

import { Message, SelectOptionData } from "@arco-design/web-vue";

const storeList = ref<SelectOptionData[]>([]);

const targetId = ref();
const sourceId = ref();
const t = translate("价签管理");
const tc = translate("公共模块");

const confirm = async () => {
  const { msg } = await transportAll(targetId.value, sourceId.value);
  Message.info(msg);
};
</script>

<style lang="scss" scoped>
.overall {
  background: var(--color-bg-3);
  height: 100%;
}
</style>
