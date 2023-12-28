<template>
  <div class="table-container">
    <a-card :bordered="false">
      <div class="flex justify-between">
        <div class="flex gc-4 align-center">
          <a-button type="primary" @click="newAddly">
            {{ tc['新增'] }}
          </a-button>

          <a-popover
            trigger="click"
            position="bottom"
            :arrow-style="{ display: 'none' }"
            content-class="p-8"
          >
            <a-button>
              <IconSettings />
              {{ tc['表配置'] }}
            </a-button>
            <template #content>
              <GlobleTableConfig
                :table-config="getGoodsTableConfig().tableConfig"
              ></GlobleTableConfig>
            </template>
          </a-popover>

          <a-button @click="showColumnConfig = true">
            {{ tc['列配置'] }}
          </a-button>

          <div class="relative">
            <a-dropdown-button @click="showCategory = true">
              {{ t['分类'] }}

              <template #icon>
                <icon-down />
              </template>
              <template #content>
                <a-card
                  :bordered="false"
                  :title="t['分类']"
                  style="width: 260px"
                >
                  <div v-if="categoryList.length > 0" class="tags">
                    <a-tag
                      v-for="item in categoryList"
                      :key="item.categoryId"
                      class="cursor-pointer"
                      :color="
                        query.category === item.categoryName ? '#108ee9' : ''
                      "
                      @click="selectByCategory(item.categoryName)"
                    >
                      {{ item.categoryName }}
                    </a-tag>
                  </div>
                  <template v-else>
                    <a-empty></a-empty>
                  </template>
                  <template #extra>
                    <a-tag
                      color="red"
                      class="cursor-pointer"
                      @click="resetQuery"
                    >
                      {{ t['清空'] }}
                    </a-tag>
                  </template>
                </a-card>
              </template>
            </a-dropdown-button>

            <Category></Category>
          </div>

          <a-select
            v-model="query.scope"
            style="width: 160px"
            :options="scopeOptions"
            @change="getList"
          >
          </a-select>
        </div>

        <div class="flex align-center gc-4">
          <!-- <GlobalUpload
            :download-array="downloadArray"
            :upload-array="uploadArray"
            url="/goods/goods/xlsx"
          /> -->

          <a-button type="outline" @click="exportManifestFile">
            {{ t['导出商品清单'] }} <IconExport />
          </a-button>
          <a-dropdown>
            <a-button>{{ t['共享'] }} <IconDown /></a-button>
            <template #content>
              <a-doption
                v-for="(item, key) in shareOptions"
                :key="key"
                @click="item.action"
              >
                {{ item.title }}
              </a-doption>
            </template>
          </a-dropdown>
          <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
        </div>
      </div>
    </a-card>
    <GlobalSearch
      v-model:keyword="query.keyword"
      class="py-24"
      :placeholder="`${t['商品名称']},${t['条形码']},${t['部门']}`"
      @search="search"
      @reset="resetQuery"
    />
    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        v-model:selectedKeys="selectedKeys"
        :scroll="{ x: '100%', y: `${comTableConfig.height}px` }"
        :columns="columnsData"
        :loading="tableLoading"
        :page-position="comTableConfig.pagePosition"
        :bordered="{
          bodyCell: comTableConfig.bordered.bodyCell,
          wrapper: comTableConfig.bordered.wrapper,
          headerCell: comTableConfig.bordered.headerCell,
          cell: comTableConfig.bordered.cell,
        }"
        :data="tableData"
        :row-selection="{
          showCheckedAll: true,
          type: 'checkbox',
          onlyCurrent: false,
        }"
        row-key="goodsId"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: comTableConfig.pagination.showJumper,
          showPageSize: comTableConfig.pagination.showPageSize,
          showTotal: comTableConfig.pagination.showTotal,
          simple: comTableConfig.pagination.simple,
          showMore: comTableConfig.pagination.showMore,
        }"
        @row-dblclick="rowDblClick"
        @page-change="pageChange"
        @page-size-change="pageSizeChange"
      >
        <template #index="{ rowIndex }">{{ rowIndex + 1 }}</template>
        <template #goodsPhoto="{ record }">
          <div style="height: 60px">
            <a-image
              v-if="!!record.goodsPhoto"
              :src="record.goodsPhoto"
              :preview="false"
              fit="contain"
              height="60"
            ></a-image>
          </div>
        </template>
        <template #optional="{ record }">
          <div>
            <a-link @click="editItem(record)">
              {{ tc['编辑'] }}
            </a-link>

            <InDelete :disabled="record.disable" @ok="delByIds(record.goodsId)">
              {{ tc['删除'] }}
            </InDelete>
          </div>
        </template>

        <template #share="{ record }">
          <template v-if="Number(record.share) === 0">
            <icon-stop style="color: red" />
          </template>

          <template v-else>
            <IconCheck style="color: green" />
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal
      v-model:visible="showGoods"
      :draggable="true"
      :title="tc['操作']"
      :mask-closable="false"
      width="740px"
      :footer="!form.disable"
      :body-style="{ height: '600px' }"
    >
      <a-tabs default-active-key="1" size="medium">
        <a-tab-pane key="1" :title="t['基础字段']">
          <static-form :get-list="getList" />
        </a-tab-pane>
        <a-tab-pane key="2" :title="t['拓展字段']">
          <extends-form />
        </a-tab-pane>
      </a-tabs>
      <template v-if="!form.disable" #footer>
        <a-button @click="submit">{{ tc['保存'] }}</a-button>
      </template>
    </a-modal>

    <ColumnConfig v-model:show="showColumnConfig"></ColumnConfig>
  </div>
</template>

<script setup lang="ts">
  import useTableConfig from '@/hook/useTableConfig';
  import { computed, onMounted, ref } from 'vue';
  import { Message } from '@arco-design/web-vue';
  import {
    delGoods,
    downloadFile,
    getGoods,
    listGoods,
    manifestFile,
    setGoodsIsPrivate,
    setGoodsIsPrivateBatch,
  } from '@/api/service/goods/goods';
  import GlobleTableConfig from '@/views/admin/components/GlobleTableConfig.vue';
  import { Goods } from '@/api/service/goods/types';
  import translate from '@/hook/useTranslate';
  import { useEventBus } from '@vueuse/core';
  import { getGoodsTableConfig } from '@/store/modules/form/form.utils';
  import { queryField } from '@/api/service/field/field';
  import { scopeOptions } from '@/data/system/selection';
  import { IResponse } from '@/interface/http/IAxios';
  import InDelete from '../../components/InDelete.vue';
  import ColumnConfig from './column-config/ColumnConfig.vue';
  import columns from './columns';

  import StaticForm from './static-form/static-form.vue';
  import ExtendsForm from './extends-form/extends-form.vue';
  import { form, fileList, extendsFields, showGoods, resetForm } from './form';
  import GlobalUpload from '../../components/GlobalUpload.vue';
  import GlobalSearch from '../../components/GlobalSearch.vue';
  import Category from './category/category.vue';
  import { categoryList, showCategory } from './category/category';

  const bus = useEventBus<string>('submit');
  const t = translate('商品信息');
  const tc = translate('公共模块');

  const tableLoading = ref(false);
  const { selectedKeys } = useTableConfig([]);
  const tableData = ref([] as Array<Goods>);
  const showColumnConfig = ref(false);

  const queryObject = {
    pageNum: 1,
    pageSize: 20,
    total: 0,
    orderByColumn: 'goods_id',
    isAsc: 'desc',
    /* Query bar code conditions */
    barCode: '',
    /* Search the condition of the product name */
    keyword: '',
    // If you need to go through another query, just create a new field here
    // These fields must come from the "./columns" file
    retailPrice: '',
    category: '',
    scope: '3',
  };
  // This corresponds to the search conditions.
  const query = ref({
    ...queryObject,
  });
  const getResult = (result: IResponse<any>) => {
    if (result.code === 200) {
      Message.success(result.msg);
    }
  };
  /*  */
  const shareOptions = [
    {
      title: t.value['所有商品公开'],
      async action() {
        const result = await setGoodsIsPrivate(1);
        getResult(result);
      },
    },
    {
      title: t.value['所有商品私有'],
      async action() {
        const result = await setGoodsIsPrivate(0);
        getResult(result);
      },
    },
    {
      title: t.value['选中商品公开'],
      async action() {
        const result = await setGoodsIsPrivateBatch(1, selectedKeys.value);
        getResult(result);
      },
    },
    {
      title: t.value['选中商品私有'],
      async action() {
        const result = await setGoodsIsPrivateBatch(0, selectedKeys.value);
        getResult(result);
      },
    },
  ];
  async function getList() {
    tableLoading.value = true;
    const res = await listGoods({
      ...query.value,
    });
    tableData.value = res.rows;
    query.value.total = res.total;
    tableLoading.value = false;

    const { data: fields } = await queryField();

    tableData.value = tableData.value.map((e) => {
      if (e.expands) {
        e.expands.forEach((v) => {
          const target = fields.find((m: any) => {
            if (m.fieldId === v.fieldId) {
              return m;
            }
            return null;
          });
          if (!target) return;
          //    @ts-ignore
          e[target.fieldCode] = v.value;
        });
      }
      return e;
    });
  }

  const downloadArray = [
    {
      text: t.value['商品新增模版'],
      type: 0,
    },
    {
      text: t.value['商品批量新增'],
      type: 0,
    },
  ];

  const uploadArray = [
    {
      text: t.value['商品改价模板'],
      type: 1,
    },
    {
      text: t.value['商品批量改价'],
      type: 1,
    },
  ];

  onMounted(async () => {
    await getList();
  });
  function pageChange(index: number) {
    query.value.pageNum = index;
    getList();
  }

  const newAddly = () => {
    resetForm();
    form.value.expands = extendsFields.value;
    showGoods.value = true;
  };
  const delByIds = async (id?: any) => {
    let ids = [];
    if (id) {
      ids = [id];
    } else {
      ids = selectedKeys.value;
    }
    const result = await delGoods(ids);
    if (result.code === 200) {
      Message.success(result.msg);
      getList();
    }
    selectedKeys.value = [];
  };

  /**
   * 注释: 编辑
   *
   * */
  const editItem = async (item?: any) => {
    let config = '';
    if (!item) {
      // eslint-disable-next-line prefer-destructuring
      config = selectedKeys.value[0] as any;
    } else {
      config = item.goodsId;
    }
    showGoods.value = true;
    const res = await getGoods(config);

    form.value = {
      ...res.data,
      barCode: res.data.barCode,
    };
    form.value.disable = item.disable;
    fileList.value.push(form.value.goodsPhoto);
  };
  /**
   * 注释: 保存
   *
   * */
  const submit = () => {
    bus.emit('submit');
  };

  bus.on((_, category: string) => {
    query.value.category = category;
    getList();
  });
  /**
   * 注释: 双击行编辑
   *
   * */
  const rowDblClick = (record: Goods | any) => {
    editItem(record);
  };
  const comTableConfig = computed(() => {
    return getGoodsTableConfig().tableConfig;
  });
  const columnsData = computed(() => {
    function toCamelCase(str: string): string {
      return str.replace(/[-_](\w)/g, (_, c) => c.toUpperCase());
    }
    const result = columns.value.filter((item) => {
      item.title = t.value[item.title as string] || item.title;
      item.align = 'center';
      item.slotName = toCamelCase(item.dataIndex || '');
      item.dataIndex = toCamelCase(item.dataIndex || '');

      if (!item.width) item.width = 200;
      const tableConfig = getGoodsTableConfig();

      return (
        Object.values(tableConfig.defaultField).findIndex((e) => {
          return e === item.dataIndex;
        }) > -1
      );
    });
    return result;
  });
  // const refresh = () => {
  //   query.value = {
  //     pageNum: 1,
  //     pageSize: 10,
  //     total: 0,
  //     orderByColumn: "goods_id",
  //     goodsName: "",
  //     isAsc: "desc",
  //     barcode: "",
  //   };
  //   getList();
  // };
  const search = () => {
    query.value.pageNum = 1;
    getList();
  };
  const pageSizeChange = (size: number) => {
    query.value.pageSize = size;
    getList();
  };
  const selectByCategory = (category: string) => {
    query.value.category = category;
    getList();
  };
  const resetQuery = () => {
    query.value = {
      ...queryObject,
    };
    getList();
  };

  const exportFile = async () => {
    await downloadFile();
  };
  const exportManifestFile = async () => {
    await manifestFile();
  };
</script>

<style scoped lang="scss">
  .search-input {
    width: 400px;
    input {
      width: 300px;
      border: 2px solid #111;
      border-radius: 20px;
      text-align: center;
      color: #333;
      line-height: 36px;
    }
    button {
      border: none;
      width: 60px;
    }
  }
  .tags {
    display: grid;
    gap: 8px;
    grid-template-columns: repeat(auto-fit, 40px);
  }
</style>
