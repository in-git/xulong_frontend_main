<template>
  <a-card :title="t('Running')" class="h-full" :body-style="{ height: '100%' }">
    <div class="flex justify-between py-2 px-4 items-center border-b border-gray-100">
      <div>{{ t('Mission list') }}</div>
      <div>
        <a-button @click="getList" :loading="loading" :disabled="loading">
          {{ t('Refresh') }}
        </a-button>
      </div>
    </div>
    <a-spin v-if="historyList.length > 0" :spinning="loading">
      <ul class="py-4">
        <li
          v-for="(item, key) in historyList"
          :key="key"
          class="flex justify-between py-2 px-4 items-center"
        >
          <div>
            {{ item.clientTypeName }}
          </div>
          <div>
            <a-popconfirm :title="t('Stop')" @confirm="stop(item.clientTypeName)">
              <a-button shape="circle" type="text" danger>
                <stop-outlined />
              </a-button>
            </a-popconfirm>
          </div>
        </li>
      </ul>
    </a-spin>
    <a-empty v-else></a-empty>
  </a-card>
</template>

<script setup lang="ts">
import { getList, stopShop } from '@/api/modules';
import { historyList } from '..';

const loading = ref();
const { t } = useI18n();
const getData = async () => {
  try {
    loading.value = true;
    const { data } = await getList();
    historyList.value = data.data;
    loading.value = false;
  } catch (error) {
    loading.value = false;
  }
};
onMounted(async () => {
  getData();
});

const stop = async (id: string) => {
  await stopShop(id);
  getData();
};

defineExpose({
  getData,
});
</script>

<style lang="scss" scoped>
li {
  &:hover {
    background-color: #f8f8f8;
    cursor: pointer;
  }
}
</style>
