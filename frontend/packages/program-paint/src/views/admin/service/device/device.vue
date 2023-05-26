<template>
  <div>
    <div class="p-16 flex justify-between tag-header">
      <div class="text-14 text-bold flex gc-16 align-center">
        <div>
          {{ t["列表"] }}
        </div>
        <div class="flex gc-8">
          <a-upload
            action="/priceTag/priceTag/upload"
            accept=".xls,application/vnd.ms-excel"
          >
            <template #upload-button>
              <a-button size="mini" type="secondary">
                {{ t["批量绑定"] }}
              </a-button>
            </template>
          </a-upload>
        </div>
      </div>
      <div class="flex">
        <tagFilterVue
          @ok="getList"
          :ratio-list="ratioList"
          v-model:query="query"
        />

        <a-input-search
          size="mini"
          :button-text="tc['搜索']"
          search-button
          @search="getList"
          v-model="query.tagCode"
          @keydown.enter="getList"
        />
        <a-button status="danger" @click="resetQuery" size="mini">
          <IconRefresh />
        </a-button>
      </div>
      <div class="flex gc-4 align-center">
        <a-tag size="small">
          {{ query.pageNum }}/{{ Math.ceil(query.total / query.pageSize) }}
        </a-tag>
        <a-button-group size="mini">
          <a-button @click="prePage">
            <IconDoubleLeft />
          </a-button>
          <a-button type="primary" @click="nextPage">
            <IconDoubleRight />
          </a-button>
        </a-button-group>
      </div>
    </div>
    <div class="grid tag-container justify-around mt-16">
      <a-card
        hoverable
        v-for="(item, key) in tagList"
        :key="key"
        @dblclick="bind(item)"
        class="cursor-pointer mx-auto"
      >
        <template #title>
          <a-typography-paragraph class="mb-0" copyable>
            <span class="text-12">
              {{ item.tagCode }}
            </span>
            <template #copy-tooltip>
              {{ t["已复制"] }}
            </template>
          </a-typography-paragraph>
        </template>
        <template #extra>
          <a-button size="mini" type="outline" @click="bind(item)">
            {{ t["绑定"] }}
          </a-button>
        </template>
        <template #cover>
          <div class="text-center py-8" style="background-color: #f8f8f8">
            <a-image :src="item.imgSrc" height="100px" />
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
                <a-col :span="12"> {{ t["信号"] }} </a-col>
                <a-col :span="12" class="text-right">
                  <a-progress :percent="item.rssi / 100" />
                </a-col>
              </a-row>
              <a-row>
                <a-col :span="12">
                  <span class="text-12 text-nowrap">
                    {{ t["是否在线"] }}
                  </span>
                </a-col>
                <a-col :span="12" class="text-right">
                  <a-tag :color="item.status === '1' ? 'red' : 'green'">
                    {{ isOnline(item.status) }}
                  </a-tag>
                </a-col>
              </a-row>
              <a-row>
                <a-col :span="12"> {{ t["尺寸"] }} </a-col>
                <a-col :span="12" class="text-right">
                  <a-tag>{{ item.resolutionDesc }}</a-tag>
                </a-col>
              </a-row>
            </a-space>
          </template>
        </a-card-meta>
        <template #actions>
          <a-button size="mini">解绑</a-button>
        </template>
      </a-card>
    </div>
    <a-modal
      :title="t['操作']"
      v-model:visible="showDispatchUI"
      fullscreen
      :footer="false"
      body-class="h-100"
    >
      <Dispatch />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { listPriceTag, light } from "@/api/service/priceTag/priceTag";
import { Tag } from "@/api/service/priceTag/types";
import { onMounted } from "vue";
import { ref } from "vue";
import Dispatch from "./dispatch.vue";
import { form } from "./form";
import translate from "@/hook/useTranslate";
import tagFilterVue from "../../components/tag-filter.vue";
import { isOnline } from "@/data/system/status";
import { listResolution } from "@/api/service/resolution/resolution";
import { SelectOptionData } from "@arco-design/web-vue";
const tc = translate("公共模块");
const ratioList = ref<Array<SelectOptionData>>([]);
const t = translate("绑定下发");
const showDispatchUI = ref(false);
const tagList = ref<Array<Tag>>([]);

const query = ref({
  tagCode: "",
  pageSize: 20,
  pageNum: 1,
  total: 0,
});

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
    query.value.pageNum--;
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
 * todo:绑定
 *
 * */
const bind = (item: Tag) => {
  showDispatchUI.value = true;
  form.value = { ...item };
};
/**
 * todo:获取列表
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

const resetQuery = () => {
  query.value = {
    tagCode: "",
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
  box-shadow: 0 0 25px #80808062;
  position: sticky;
  top: 64px;
  z-index: 10;
  background-color: white;
}
</style>
