<template>
  <div class="part flex">
    <div class="tags pl-4">
      <a-card>
        <template #title>
          <span class="text-12"
            >{{ t['已选择的标签'] }} 【{{ selectedKeys.length }}】</span
          >
        </template>
        <ul v-if="selectedList.length > 0">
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
          <a-empty> {{ t['没有选择任何价签'] }} </a-empty>
        </div>
      </a-card>
    </div>
    <div class="px-14 flex align-center">
      <img :src="arrowPng" width="24" />
    </div>
    <a-card class="flex-1 stores">
      <template #title>
        <div class="flex justify-between">
          <span class="text-12"
            >{{ t['门店列表'] }} {{ storeList.length }}】
          </span>
          <div class="flex justify-between">
            <a-button
              type="primary"
              :disabled="!storeId || selectKeys.length > 0"
              @click="finished"
              >{{ tc['完成'] }}
            </a-button>
          </div>
        </div>
      </template>
      <ul class="p-12">
        <li
          v-for="(item, key) in storeList"
          :key="key"
          class="flex flex-col"
          :class="{ active: storeId === item.value }"
          @click="selectStore(item.value)"
        >
          <div class="info-item">
            <icon-archive size="16" />
            <div> {{ item.label }} </div>
          </div>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
  import devicePng from '@/assets/image/device.png';
  import { computed, ref, onMounted } from 'vue';
  import { listStore, options } from '@/api/service/store/store';
  import arrowPng from '@/assets/image/arrow-double-right.png';
  import { transportPart } from '@/api/service/priceTag/priceTag';
  import { getResult } from '@/utils/form';
  import { SelectOptionData } from '@arco-design/web-vue';
  import translate from '@/hook/useTranslate';
  import { selectedKeys, tableData } from '../form';
  import { selectKeys } from '../../goods/category/category';

  const t = translate('价签管理');
  const tc = translate('公共模块');
  const storeList = ref<SelectOptionData[]>([]);
  const storeId = ref();
  const getStores = async () => {
    const { data } = await options();
    // storeList.value = data;
    storeList.value = data;
  };
  const selectStore = (id: any) => {
    storeId.value = id;
  };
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
  $max-height: 420px;
  .part {
    height: 100%;
    font-size: 12px;
  }
  .tags {
    width: 280px;
    background: var(--color-bg-3);
    ul {
      display: grid;
      overflow-y: auto;
      grid-template-columns: 1fr 1fr;
      max-height: $max-height;
      padding: 8px;
      background: var(--color-bg-3);
      gap: 8px;
      li {
        color: #666;
        height: 42px;
        padding: 0 8px;
        background: var(--color-bg-3);
        border-radius: 4px;
        font-size: 12px;
        color: var(--color-text-1);
      }
    }
  }
  .stores {
    ul {
      display: grid;
      gap: 8px;
      grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
      flex-wrap: wrap;
      overflow-y: auto;
      background: var(--color-bg-3);
      max-height: $max-height;
    }
    %active {
      border: 1px solid #2c9ef4;
      box-shadow: 0 0 25px #88888825;
    }
    li {
      font-size: 12px;
      height: fit-content;
      background: var(--color-bg-3);
      border-radius: 4px;
      padding: 8px;
      border: 1px solid transparent;
      width: 120px;
      cursor: pointer;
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
        max-width: 70px;

        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }
</style>
