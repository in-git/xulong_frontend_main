<template>
  <div class="goods-list">
    <a-card :title="t['商品列表']" :loading="loading">
      <div class="flex gc-8 align-center">
        <span>{{ t['选择屏幕'] }}</span>
        <a-radio-group v-model="currentScreen" type="button">
          <a-radio
            v-for="(item, key) in goodsList"
            :key="key"
            :value="item.label"
          >
            {{ t[aliasOptions[item.label]] }}
          </a-radio>
        </a-radio-group>
      </div>
      <a-divider />
      <a-table
        v-model:selectedKeys="selectedKeys"
        :data="goodsData"
        :columns="watchColumn"
        row-key="goodsId"
        size="mini"
        v-bind="tableConfig"
        :pagination="{
          pageSize: query.pageSize,
          current: query.pageNum,
          total: query.total,
        }"
        @page-change="pageChange"
        @cell-click="cellClick"
      >
        <template #optional="{ record }">
          <div class="flex gc-4 justify-center">
            <a-button shape="circle" @click="editGoods()">
              <icon-edit />
            </a-button>
            <a-button
              :status="status(record.goodsId)"
              shape="circle"
              @click="selectGoods(record)"
            >
              <icon-check />
            </a-button>
          </div>
        </template>
      </a-table>
      <template #extra>
        <a-input-search
          v-model="query.goodsName"
          :placeholder="t['商品名称']"
          @keydown.enter="search"
          @search="search"
        ></a-input-search>
      </template>
    </a-card>
  </div>
</template>

<script setup lang="ts">
  import { listGoods } from '@/api/service/goods/goods';
  import { Goods } from '@/api/service/goods/types';
  import translate, { useTranslateTable } from '@/hook/useTranslate';
  import { TableColumnData } from '@arco-design/web-vue';
  import { onMounted, watch, ref } from 'vue';
  import { preview } from '@/api/service/device/device';
  import useTableConfig from '@/hook/useTableConfig';
  import { useRouter } from 'vue-router';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { aliasOptions } from '@/data/system/selection';
  import { form, goodsList, selectedKeys, showDispatch } from './form';

  const router = useRouter();

  const currentScreen = ref('a');

  const loading = ref(true);

  const t = translate('价签管理');

  const queryObject: IQueryParams = {
    pageNum: 1,
    pageSize: 20,
    total: 0,
    orderByColumn: 'goods_id',
    goodsName: '',
    isAsc: 'desc',
  };

  const query = ref({
    ...queryObject,
  });

  const columns: Array<TableColumnData> = [
    { title: '商品名称', dataIndex: 'goodsName' },
    { title: '零售价', dataIndex: 'retailPrice' },
    {
      title: t.value['操作'],
      dataIndex: 'optional',
      slotName: 'optional',
      align: 'center',
    },
  ];

  const { tableConfig } = useTableConfig(columns);

  const watchColumn = useTranslateTable('商品信息', columns);
  const goodsData = ref<Array<Goods>>([]);

  const selectGoods = (item: Goods) => {
    selectedKeys.value = [];
    form.value.goodsId = item.goodsId;
    goodsList.value.forEach((e) => {
      if (e.label === currentScreen.value) {
        e.value = item.goodsId;
      }
    });
    selectedKeys.value.push(item.goodsId);
    if (goodsList.value.length === 0) {
      goodsList.value = [
        {
          label: 'a',
          value: form.value.goodsId,
        },
      ];
    }
    preview({
      goodsList: goodsList.value,
      templateId: form.value.templateId,
    }).then((res) => {
      form.value.imgSrc = res.data;
    });
  };

  const cellClick = (object: any) => {
    selectGoods(object);
  };

  const getList = async () => {
    loading.value = true;
    const { rows, total } = await listGoods(query.value);
    goodsData.value = rows;
    query.value.total = total;
    loading.value = false;
  };

  onMounted(async () => {
    getList();
  });

  const editGoods = () => {
    router.push({
      path: '/goods',
    });
  };

  /**
   * 注释: 改变页码
   *
   * */
  const pageChange = (index: number) => {
    query.value.pageNum = index;
    getList();
  };

  const search = () => {
    query.value.pageNum = 1;
    getList();
  };

  watch(showDispatch, () => {
    query.value.goodsName = '';
    getList();
  });
  const status = (
    goodsId: string
  ): 'normal' | 'success' | 'warning' | 'danger' | undefined => {
    let result;
    if (form.value.goodsList!.length === 0) {
      return goodsId === form.value.goodsId ? 'success' : 'normal';
    }
    goodsList.value = form.value.goodsList!;
    goodsList.value.forEach((e) => {
      if (e.value === goodsId) {
        result = 'success';
      }
    });
    return result;
  };
</script>

<style lang="scss" scoped>
  .goods-list {
    width: 400px;
    height: 100%;
    overflow: hidden;
    overflow-y: auto;
  }
</style>
