<template>
  <div class="part flex">
    <div class="tags p-12">
      <div class="text-14">已选择价签【{{ selectedKeys.length }}】</div>
      <ul v-if="selectedList.length > 0" class="mt-8">
        <li
          v-for="(item, key) in selectedList"
          :key="key"
          class="flex align-center gc-6"
        >
          <img :src="devicePng" width="20" />
          <div> {{ item.slice(10, -1) }} </div>
        </li>
      </ul>
      <div v-else class="text-center text-999 empty">
        <a-empty> 没有选择任何价签 </a-empty>
      </div>
    </div>
    <div class="px-14 flex align-center">
      <img :src="arrowPng" width="24" />
    </div>
    <div class="stores flex-1 p-12 flex flex-col">
      <div class="flex justify-between align-center">
        <div class="mb-8 text-bold text-14">门店列表 </div>
        <div class="flex justify-between">
          <a-button
            size="mini"
            type="primary"
            :disabled="!storeId || selectKeys.length > 0"
            @click="finished"
            >完成
          </a-button>
        </div>
      </div>
      <a-divider margin="8px" />
      <div class="flex-1">
        <ul>
          <li
            v-for="(item, key) in storeList"
            :key="key"
            class="flex flex-col"
            :class="{ active: storeId === item.id }"
            @click="selectStore(item.id)"
          >
            <div class="info-item">
              <icon-gift></icon-gift>
              <div> {{ item.storeName }} </div>
            </div>
            <div class="info-item">
              <icon-user />
              <div> {{ item.storeManager }}</div>
            </div>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import devicePng from '@/assets/image/device.png';
  import { computed, ref, onMounted } from 'vue';
  import { IStore } from '@/api/service/store/types';
  import { listStore, options } from '@/api/service/store/store';
  import arrowPng from '@/assets/image/arrow-double-right.png';
  import { transportPart } from '@/api/service/priceTag/priceTag';
  import { getResult } from '@/utils/form';
  import { selectedKeys, tableData } from '../form';
  import { selectKeys } from '../../goods/category/category';

  const storeList = ref<IStore[]>([]);
  const storeId = ref<string>('');
  const getStores = async () => {
    const { rows } = await listStore({
      pageSize: 100,
    });
    // storeList.value = data;
    storeList.value = rows;
  };
  const selectStore = (id: string) => {
    storeId.value = id;
  };

  options().then((res) => {
    console.log(res);
  });
  const finished = async () => {
    const result = await transportPart(storeId.value, selectedKeys.value);

    getResult(result, null, null);
  };
  onMounted(() => {
    getStores();
  });
  const selectedList = computed(() => {
    return selectedKeys.value.map((e) => {
      tableData.value.forEach((v) => {
        if (v.tagId === e) {
          e = v.tagCode;
        }
      });
      return e;
    });
  });
</script>

<style lang="scss" scoped>
  $max-height: 480px;
  .part {
    height: 100%;
    font-size: 12px;
  }
  .tags {
    width: 280px;
    background-color: #f8f8f8;
    ul {
      display: grid;
      overflow-y: auto;
      grid-template-columns: 1fr 1fr;
      max-height: $max-height;
      padding: 8px;
      background-color: #f5f2f3;
      gap: 8px;
      li {
        color: #666;
        height: 42px;
        padding: 0 8px;
        background-color: white;
        border-radius: 4px;
      }
    }
  }
  .stores {
    background-color: #eee;
    ul {
      display: grid;
      gap: 8px;
      grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
      flex-wrap: wrap;
      overflow-y: auto;
      background-color: #f5f2f3;
      max-height: $max-height;
    }
    %active {
      border: 1px solid #2c9ef4;
      box-shadow: 0 0 25px #88888825;
    }
    li {
      height: fit-content;
      background-color: white;
      border-radius: 4px;
      padding: 8px;
      border: 1px solid transparent;
      &:hover {
        @extend %active;
      }
    }
    li.active {
      @extend %active;
    }
    .store-name {
      max-width: 100px;
      overflow: hidden;
      white-space: nowrap;
      text-overflow: ellipsis;
    }
    .info-item {
      display: flex;
      align-items: center;
      gap: 8px;
      div {
        white-space: nowrap;
        max-width: 120px;

        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }
</style>
