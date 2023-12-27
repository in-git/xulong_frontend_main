<template>
  <div class="template-list">
    <a-card :bordered="false">
      <template #title>
        <div class="card-header flex gc-4">
          <span>{{ t['模板列表'] }}</span>
          <a-tag>{{ form.resolutionDesc }}</a-tag>
        </div>
      </template>
      <template #extra>
        <div class="flex gc-4">
          <a-button-group>
            <a-button @click="prePage">
              <icon-left />
            </a-button>
            <a-tag>
              {{ query.pageNum }}/{{ Math.ceil(query.total / query.pageSize) }}
            </a-tag>
            <a-button type="primary" @click="nextPage">
              <icon-right />
            </a-button>
          </a-button-group>
        </div>
      </template>
      <a-input-search
        v-model="query.templateName"
        :placeholder="t['请输入模板名称']"
        class="mb-8"
        @keydown.enter="getList"
        @search="getList"
      ></a-input-search>
      <a-spin :loading="loading" class="w-100 h-100">
        <ul v-if="templateList.length" class="grid-list">
          <li
            v-for="(item, key) in templateList"
            :key="key"
            class="cursor-pointer p-4"
            :class="{ active: form.templateId === item.templateId }"
            @click="selectItem(item)"
          >
            <a-image
              :src="item.imgSrc"
              width="100%"
              height="100px"
              :preview="false"
              :description="item.templateName"
            >
            </a-image>
          </li>
        </ul>
        <div v-else class="w-100 flex flex-s empty">
          <a-empty />
        </div>
      </a-spin>
    </a-card>
  </div>
</template>

<script setup lang="ts">
  import { listTemplate } from '@/api/service/template/template';
  import { EMAJOR, ITemplate } from '@/api/service/template/types';
  import { onMounted, onUpdated, ref, watch } from 'vue';
  import { preview } from '@/api/service/device/device';
  import translate from '@/hook/useTranslate';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { goodsList, showDispatch } from './form';
  import { form } from '../priceTag/form';

  const t = translate('绑定下发');
  const templateList = ref<Array<ITemplate>>([]);
  const loading = ref(true);
  const query = ref<Required<IQueryParams>>({
    pageSize: 20,
    templateId: '',
    pageNum: 1,
    total: 0,
    resolutionId: '',
    templateName: '',
    major: EMAJOR.MAIN,
    orderByColumn: 'create_time',
    isAsc: 'desc',
  });
  const getList = async () => {
    loading.value = true;

    query.value.resolutionId = form.value.resolutionId || '';
    const { total, rows } = await listTemplate(query.value);
    templateList.value = rows.map((item) => {
      item.imgSrc += `?cache=${Math.random().toFixed(4)}`;
      return item;
    });
    query.value.total = total;
    loading.value = false;
  };

  const prePage = () => {
    if (query.value.pageNum >= 2) {
      query.value.pageNum -= 1;
      templateList.value = [];
      getList();
    }
  };

  const nextPage = () => {
    const pages = Math.ceil(query.value.total / query.value.pageSize);
    if (query.value.pageNum < pages) {
      templateList.value = [];
      query.value.pageNum += 1;
      getList();
    }
  };

  const selectItem = async (item: ITemplate) => {
    form.value.templateId = item.templateId!;

    goodsList.value = item.goodsList!;

    const params = item.goodsList!.map((e) => {
      form.value.goodsList.forEach((v) => {
        if (v.label === e.label) {
          e.value = v.value;
        }
      });
      return e;
    });

    const { data } = await preview({
      templateId: form.value.templateId,
      goodsList: params,
      tagCode: form.value.tagCode,
    });
    form.value.imgSrc = data;
  };

  onMounted(() => {
    query.value.resolutionId = form.value.resolutionId ?? '';
    query.value.templateName = '';
  });

  watch(showDispatch, () => {
    query.value.pageNum = 1;
    getList();
  });
</script>

<style lang="scss" scoped>
  .template-list {
    .card-header {
      position: sticky;
      top: 0;
    }
    .empty {
      height: calc(100vh - 230px);
    }
    .grid-list {
      height: calc(100vh - 230px);
      overflow-y: auto;
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(150px, 0.5fr));
      grid-template-rows: repeat(auto-fit, 100px);
      column-gap: 10px;
      row-gap: 20px;
    }
    @media screen and (max-width: 1610px) {
      /* 样式代码 */
      .grid-list {
        grid-template-columns: 1fr;
      }
    }
    li.active,
    li:hover {
      border: 2px dashed rgb(var(--primary-6));
      ::v-deep(.arco-image) {
        filter: opacity(1) !important;
      }
    }
    li {
      height: fit-content;
      border: 2px solid transparent;
      // ::v-deep(.arco-image) {
      //   filter: grayscale(100%) !important;
      // }
    }
  }
</style>
