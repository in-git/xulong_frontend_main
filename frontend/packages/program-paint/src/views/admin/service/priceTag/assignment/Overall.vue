<template>
  <div class="overall flex gc-4 flex-col gr-4">
    <div class="flex justify-between align-center head">
      <span>{{ t['门店列表'] }} 【{{ storeList.length }}】</span>
      <a-button
        type="primary"
        :disabled="!targetId || !sourceId"
        @click="confirm"
        >{{ tc['确定'] }}
      </a-button>
    </div>
    <div class="flex gc-4 flex-1">
      <div class="flex-1 source">
        <a-card :body-style="{ height: '420px' }">
          <template #title>
            <span class="text-12">{{ t['源门店'] }}</span></template
          >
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
        </a-card>
      </div>
      <div class="px-14 flex align-center">
        <img :src="arrowPng" width="24" />
      </div>
      <div class="flex-1 target">
        <a-card :body-style="{ height: '420px' }">
          <template #title>
            <span class="text-12">{{ t['目标门店'] }}</span>
          </template>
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
        </a-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { transportAll } from '@/api/service/priceTag/priceTag';
  import { options } from '@/api/service/store/store';
  import arrowPng from '@/assets/image/arrow-double-right.png';
  import translate from '@/hook/useTranslate';
  import { getResult } from '@/utils/form';
  import { SelectOptionData } from '@arco-design/web-vue';
  import { onMounted, ref } from 'vue';

  const storeList = ref<SelectOptionData[]>([]);

  const targetId = ref();
  const t = translate('价签管理');
  const tc = translate('公共模块');
  const sourceId = ref();
  const getStoreList = async () => {
    const { data } = await options();
    storeList.value = data;
  };
  const confirm = async () => {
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
