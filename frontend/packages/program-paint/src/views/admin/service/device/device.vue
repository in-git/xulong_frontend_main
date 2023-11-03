<template>
  <div>
    <div class="p-16 flex justify-between tag-header">
      <div class="text-14 text-bold flex gc-16 align-center">
        <div>
          {{ t['列表'] }}
        </div>
        <a-button size="mini" @click="$emit('update:mode', !mode)">
          {{ t['表格'] }}
        </a-button>
      </div>
      <div class="flex gc-4">
        <!-- <tagFilterVue
          @ok="getList"
          :ratio-list="ratioList"
          v-model:query="query"
        /> -->

        <!-- <a-input-search
          size="mini"
          search-button
          @search="getList"
          v-model="query.tagCode"
          @keydown.enter="getList"
        />
        <a-button status="danger" @click="resetQuery" size="mini">
          <IconRefresh />
        </a-button> -->
        <GlobalSearch
          v-model:keyword="query.tagCode"
          :placeholder="t['请输入价签编码']"
          @search="getList"
        />
      </div>
      <div class="flex gc-4 align-center">
        <a-button-group size="mini">
          <a-button @click="prePage">
            <IconLeft />
          </a-button>
          <a-tag>
            {{ query.pageNum }}/{{ Math.ceil(query.total / query.pageSize) }}
          </a-tag>
          <a-button type="primary" @click="nextPage">
            <IconRight />
          </a-button>
        </a-button-group>
      </div>
    </div>

    <div class="grid tag-container justify-around mt-16">
      <a-card
        v-for="(item, key) in tagList"
        :key="key"
        hoverable
        class="cursor-pointer mx-auto"
        @dblclick="bind(item)"
      >
        <template #title>
          <a-typography-paragraph class="mb-0" copyable>
            <span class="text-12">
              {{ item.tagCode }}
            </span>
            <template #copy-tooltip>
              {{ t['已复制'] }}
            </template>
          </a-typography-paragraph>
        </template>
        <template #extra>
          <a-button size="mini" type="outline" @click="bind(item)">
            {{ t['绑定'] }}
          </a-button>
        </template>
        <template #cover>
          <div class="text-center py-8" style="background-color: #f8f8f8">
            <a-image :preview="false" :src="item.imgSrc" height="100px" />
          </div>
        </template>
        <a-card-meta>
          <template #description>
            <a-space fill direction="vertical">
              <a-row>
                <a-col :span="12">ID:</a-col>
                <a-col :span="12" class="text-right">
                  <a-tag>{{ item.tagCode }}</a-tag>
                </a-col>
              </a-row>
              <a-row>
                <a-col :span="12"> {{ t['信号'] }} </a-col>
                <a-col :span="12" class="text-right">
                  <a-progress :percent="item.rssi / 100" />
                </a-col>
              </a-row>
              <a-row>
                <a-col :span="12">
                  <span class="text-12 text-nowrap">
                    {{ t['是否在线'] }}
                  </span>
                </a-col>
                <a-col :span="12" class="text-right">
                  <a-tag :color="item.status === '1' ? 'red' : 'green'">
                    {{ isOnline(item.status) }}
                  </a-tag>
                </a-col>
              </a-row>
              <a-row>
                <a-col :span="12"> {{ t['尺寸'] }} </a-col>
                <a-col :span="12" class="text-right">
                  <a-tag>{{ item.resolutionDesc }}</a-tag>
                </a-col>
              </a-row>
            </a-space>
          </template>
        </a-card-meta>
      </a-card>
    </div>
    <a-modal
      v-model:visible="showDispatchUI"
      :title="t['操作']"
      fullscreen
      :footer="false"
      body-class="p-0"
      style="
        width: 94%;
        height: 94%;
        left: 3%;
        top: 3%;
        box-shadow: 0 0 125px #3a3a3a8e;
      "
    >
      <Dispatch />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import { listPriceTag, light } from '@/api/service/priceTag/priceTag';
  import { Tag } from '@/api/service/priceTag/types';
  import { onMounted, ref } from 'vue';
  import translate from '@/hook/useTranslate';
  import { isOnline } from '@/data/system/status';
  import { listResolution } from '@/api/service/resolution/resolution';
  import { SelectOptionData } from '@arco-design/web-vue';
  import Dispatch from './dispatch.vue';
  import { form } from './form';
  import GlobalSearch from '../../components/GlobalSearch.vue';

  const ratioList = ref<Array<SelectOptionData>>([]);
  const t = translate('绑定下发');
  const showDispatchUI = ref(false);
  const tagList = ref<Array<Tag>>([]);

  const props = defineProps<{
    mode: boolean;
  }>();
  const query = ref({
    tagCode: '',
    pageSize: 20,
    pageNum: 1,
    total: 0,
  });
  /**
   * 注释:获取列表
   *
   * */
  const getList = () => {
    listPriceTag(query.value).then((res) => {
      tagList.value = res.rows.filter((item) => {
        return item;
      });
      query.value.total = res.total;
    });
  };
  const nextPage = () => {
    const pages = Math.ceil(query.value.total / 20);
    if (query.value.pageNum < pages) {
      tagList.value = [];
      query.value.pageNum += 1;
      getList();
    }
  };
  const prePage = () => {
    if (query.value.pageNum >= 2) {
      query.value.pageNum -= 1;
      tagList.value = [];
      getList();
    }
  };
  onMounted(() => {
    getList();
  });

  listResolution().then((res) => {
    ratioList.value = res.rows.map((item) => {
      return {
        label: item.description,
        value: item.resolutionId,
      };
    });
  });

  /**
   * 注释:绑定
   *
   * */
  const bind = (item: Tag) => {
    showDispatchUI.value = true;
    form.value = { ...item };
  };

  const resetQuery = () => {
    query.value = {
      tagCode: '',
      pageSize: 20,
      pageNum: 1,
      total: 0,
    };
    getList();
  };
</script>

<style lang="scss" scoped>
  .tag-container {
    grid-template-columns: repeat(auto-fit, minmax(15%, 300px));
    column-gap: 20px;
    row-gap: 20px;
    padding: 0 10px;
  }
  .tag-header {
    box-shadow: 0 0 25px #8080802a;
    position: sticky;
    top: 64px;
    z-index: 10;
    background: var(--color-fill-6);
    color: var(--color-text-1);
  }
</style>
