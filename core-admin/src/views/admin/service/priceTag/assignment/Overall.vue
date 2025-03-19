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
import { fetchStoreOptions } from "@/api/service/store/store";
import StoreTranslate from "@/components/selector/StoreTranslate.vue";

import { Message, SelectOptionData } from "@arco-design/web-vue";

const storeList = ref<SelectOptionData[]>([]);

const targetId = ref();
const sourceId = ref();
const t = translate("价签管理");
const tc = translate("公共模块");

// const getStoreList = async () => {
//   const { data } = await fetchStoreOptions();
//   storeList.value = data;
// };
const confirm = async () => {
  const { msg } = await transportAll(targetId.value, sourceId.value);
  Message.info(msg);
};
// onMounted(() => {
//   getStoreList();
// });
</script>

<style lang="scss" scoped>
.overall {
  background: var(--color-bg-3);
  height: 100%;
  font-size: 12px;

  ul {
    display: flex;
    flex-direction: column;
    gap: 8px;
    overflow-y: auto;
    height: 100%;
    background: var(--color-bg-3);
    padding: 8px;

    li {
      background: var(--color-bg-3);
      height: 32px;
      line-height: 32px;
      border-radius: 4px;
      padding: 0 12px;
      cursor: pointer;
      font-size: 12px;
      border-bottom: 1px solid #eee;

      &:hover {
        background: #eee;
      }
    }

    li.active {
      background-color: #2c9ef4;
      color: white;
      pointer-events: none;
    }

    li.disabled {
      background-color: #ddd;
      color: #666;
      cursor: not-allowed;
    }
  }

  .head {
    background: var(--color-bg-3);
    line-height: 42px;
    padding: 0 16px;
  }
}
</style>
