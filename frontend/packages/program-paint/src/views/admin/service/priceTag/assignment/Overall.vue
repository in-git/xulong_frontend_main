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
            :class="{ active: item.value === sourceId }"
            @click="sourceId = item.value"
          >
            {{ item.label }}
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
            :class="{
              active: item.value === targetId,
              disabled: item.value === sourceId,
            }"
            @click="targetId = item.value"
          >
            {{ item.label }}
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { transportAll } from '@/api/service/priceTag/priceTag';
  import { listStore, options } from '@/api/service/store/store';
  import arrowPng from '@/assets/image/arrow-double-right.png';
  import { getResult } from '@/utils/form';
  import { SelectOptionData } from '@arco-design/web-vue';
  import { onMounted, ref } from 'vue';

  const storeList = ref<SelectOptionData[]>([]);

  const targetId = ref();
  const sourceId = ref();
  const getStoreList = async () => {
    const { data } = await options();
    storeList.value = data;
  };
  const comfirm = async () => {
    const result = await transportAll(
      targetId.value || '',
      sourceId.value || ''
    );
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
      overflow-y: auto;
      max-height: calc(100% - 62px);
      li {
        background-color: white;
        height: 32px;
        line-height: 32px;
        border-radius: 4px;
        padding: 0 12px;
        cursor: pointer;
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
  }
</style>
