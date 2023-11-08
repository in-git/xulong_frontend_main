<template>
  <div class="overall flex gc-4 flex-col gr-4">
    <div class="flex justify-between">
      <div> 门店列表【{{ storeList.length }}】 </div>
      <a-button
        size="mini"
        type="primary"
        :disabled="!targetId || !sourceId"
        @click="comfirm"
        >确定</a-button
      >
    </div>
    <a-divider margin="8px"></a-divider>
    <div class="flex gc-4 flex-1">
      <div class="flex-1 source">
        <div class="mb-12 text-bold"> 源门店 </div>
        <ul>
          <li
            v-for="(item, key) in storeList"
            :key="key"
            :class="{ active: item.id === sourceId }"
            @click="sourceId = item.id"
          >
            {{ item.storeName }}
          </li>
        </ul>
      </div>
      <div class="px-14 flex align-center">
        <img :src="arrowPng" width="24" />
      </div>
      <div class="flex-1 target">
        <div class="mb-12 text-bold"> 目标门店 </div>
        <ul>
          <li
            v-for="(item, key) in storeList"
            :key="key"
            :class="{ active: item.id === targetId }"
            @click="targetId = item.id"
          >
            {{ item.storeName }}
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { transport } from '@/api/service/priceTag/priceTag';
  import { listStore } from '@/api/service/store/store';
  import { IStore } from '@/api/service/store/types';
  import arrowPng from '@/assets/image/arrow-double-right.png';
  import { getResult } from '@/utils/form';
  import { onMounted, ref } from 'vue';

  const storeList = ref<IStore[]>([]);

  const targetId = ref<string>('');
  const sourceId = ref<string>('');
  const getStoreList = async () => {
    const { rows } = await listStore({ pageSize: 100 });
    storeList.value = rows;
  };
  const comfirm = async () => {
    const result = await transport(targetId.value, undefined, sourceId.value);
    getResult(result, null, null);
  };
  onMounted(() => {
    getStoreList();
  });
</script>

<style lang="scss" scoped>
  .overall {
    background-color: #f5f2f3;
    height: 100%;
    font-size: 12px;
    padding: 12px;
    .source,
    .target {
      background-color: #f8f8f8;
      height: 100%;
      padding: 12px;
    }
    ul {
      display: flex;
      flex-direction: column;
      gap: 8px;
      li {
        background-color: white;
        height: 32px;
        line-height: 32px;
        border-radius: 4px;
        padding: 0 12px;
      }
      li.active {
        background-color: #2c9ef4;
        color: white;
      }
    }
  }
</style>
