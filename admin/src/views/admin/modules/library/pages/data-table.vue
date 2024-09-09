<template>
  <div>
    <DataHead />
    <a-card class="mt-4" :body-style="{ paddingTop: '0' }">
      <a-list
        :data-source="table.data"
        :grid="{ gutter: 12, column: 6, xs: 6, sm: 4, md: 3, lg: 4, xl: 6 }"
        :pagination="{
          pageSize: query.pageSize,
          current: query.pageNum,
          total: query.total,
          position: 'top',
          onChange,
        }"
      >
        <template #renderItem="{ item }">
          <div class="p-2 text-center border m-2 flex flex-col">
            <div class="flex-1">
              <XImage v-if="item.type === '0'" :height="120" :src="item.uri"></XImage>
              <video
                v-else-if="item.type === '1'"
                :key="item.uri"
                controls
                style="height: 120px"
                :src="item.uri"
                controlslist="nodownload"
              ></video>
            </div>
            <div class="filename text-center">{{ item.name }}{{ item.type }}</div>
          </div>
        </template>
      </a-list>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { query, table } from '../data/data';
import { list } from '../data/curd';
import DataHead from './data-head.vue';

/* 分页事件触发 */
const onChange = (page: number, pageSize: number) => {
  query.value.pageNum = page;
  query.value.pageSize = pageSize;
  list();
};
</script>

<style lang="scss" scoped>
.filename {
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
}
</style>
