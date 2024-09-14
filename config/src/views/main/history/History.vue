<template>
  <div class="history">
    <a-card title="正在运行的项目">
      <div class="flex justify-between py-2 px-4 items-center border-b border-gray-100">
        <div>任务列表</div>
        <div>
          <a-button @click="getList" :loading="loading">刷新</a-button>
        </div>
      </div>
      <a-spin v-if="historyList.length > 0" :spinning="loading">
        <ul>
          <li
            v-for="(item, key) in historyList"
            :key="key"
            class="flex justify-between py-2 px-4 items-center"
          >
            <div>
              {{ item.clientTypeName }}
            </div>
            <div>
              <a-popconfirm title="是否结束任务" @confirm="stop(item.clientTypeName)">
                <a-button type="text" danger>
                  <stop-outlined />
                </a-button>
              </a-popconfirm>
            </div>
          </li>
        </ul>
      </a-spin>
      <a-empty v-else></a-empty>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { getList, stopShop } from '@/api/modules';
import { historyList } from '..';

const loading = ref();
const getData = async () => {
  loading.value = false;
  const { data } = await getList();
  historyList.value = data.data;
  loading.value = false;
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
