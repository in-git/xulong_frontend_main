<template>
  <div v-if="showCategory" ref="target" class="category flex flex-col gr-4">
    <div class="flex justify-between align-center">
      <div>{{ t['分类列表'] }}</div>
      <div class="cursor-pointer">
        <IconClose @click="showCategory = false"></IconClose>
      </div>
    </div>

    <div class="toolbar">
      <a-popover v-model:popup-visible="popover" position="bl" trigger="click">
        <a-button size="mini"> {{ tc['新增'] }} <IconPlus /></a-button>
        <template #content>
          <a-input
            v-model="categoryName"
            size="mini"
            placeholder="请输入分类名"
          ></a-input>
          <div class="text-right">
            <a-button
              size="mini"
              class="mt-8 w-100"
              type="primary"
              @click="newItem"
            >
              {{ tc['确定'] }}
            </a-button>
          </div>
        </template>
      </a-popover>
    </div>
    <div class="list">
      <a-table
        v-model:selected-keys="selectKeys"
        :row-selection="{
          showCheckedAll: true,
          type: 'checkbox',
          onlyCurrent: false,
        }"
        row-key="categoryId"
        table-layout-fixed
        :data="categoryList"
        :columns="columns"
        :pagination="{
          pageSize: query.pageSize,
          current: query.current,
          total: query.total,
        }"
        @page-change="pageChange"
      >
        <template #actions="{ record }">
          <div class="text-center flex gc-4 justify-center">
            <InDelete @ok="deleteItem(record)">
              <IconDelete />
            </InDelete>
          </div>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue';
  import {
    addCategory,
    deleteCategory,
    listCategory,
  } from '@/api/service/goods/category';
  import { GoodsCategory } from '@/api/service/goods/types';
  import { onClickOutside } from '@vueuse/core';
  import { Message } from '@arco-design/web-vue';
  import translate from '@/hook/useTranslate';
  import InDelete from '@/views/admin/components/InDelete.vue';
  import { showCategory, categoryList, columns, selectKeys } from './category';

  const t = translate('商品信息');
  const tc = translate('公共模块');
  const categoryName = ref<string>('');
  const target = ref();
  const popover = ref();
  const query = ref({
    pageSize: 10,
    total: 0,
    current: 1,
  });

  const getList = async () => {
    const data = await listCategory({
      pageSize: query.value.pageSize,
      pageNum: query.value.current,
      orderByColumn: 'create_time',
      isAsc: 'desc',
    });
    query.value.total = data.total;
    categoryList.value = [];
    data.rows.forEach((e) => {
      categoryList.value.push(e);
    });
  };
  const deleteItem = async (item: GoodsCategory) => {
    const { msg, code } = await deleteCategory([item.categoryId]);
    if (code === 200) {
      Message.success(msg);
    } else {
      Message.warning(msg);
    }
    getList();
  };

  const pageChange = (index: number) => {
    query.value.current = index;
    getList();
  };
  onMounted(() => {
    getList();
  });
  const newItem = async () => {
    popover.value = false;
    await addCategory({
      categoryName: categoryName.value,
    });
    categoryName.value = '';
    getList();
  };
  onClickOutside(target, (e) => {
    // eslint-disable-next-line no-shadow
    const target = e.target as HTMLElement;
    if (!target.closest('.arco-trigger-popup')) {
      showCategory.value = false;
    }
  });
</script>

<style lang="scss" scoped>
  @import './category.scss';
</style>
