<template>
  <div>
    <div class="p-16 flex justify-between tag-header">
      <div class="text-14 text-bold flex gc-16 align-center">
        <div>
          {{ t["列表"] }}
          <a-tag>
            {{ query.pageNum }}/{{ Math.ceil(query.total / query.pageSize) }}
          </a-tag>
        </div>
        <div class="flex gc-8">
          <a-upload
            action="/priceTag/priceTag/upload"
            accept=".xls,application/vnd.ms-excel"
          >
            <template #upload-button>
              <a-button type="secondary">{{ t["批量绑定"] }}</a-button>
            </template>
          </a-upload>
          <a-button type="secondary" @click.self="upgradeHardware">
            {{ t["升级硬件"] }}
          </a-button>
        </div>
      </div>
      <div class="flex">
        <a-button @click="getTagList">
          <IconRefresh />
        </a-button>
        <a-input-search
          :button-text="tc['搜索']"
          search-button
          @search="getTagList"
          v-model="query.tagCode"
          @keydown.enter="getTagList"
        />
      </div>
      <div class="flex gc-4 align-center">
        <a-button-group>
          <a-button @click="prePage">
            <icon-left />
            {{ t["上一页"] }}
          </a-button>
          <a-button type="primary" @click="nextPage">
            {{ t["下一页"] }}
            <icon-right />
          </a-button>
        </a-button-group>
      </div>
    </div>
    <div class="grid tag-container mt-16">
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
          </a-typography-paragraph>
        </template>
        <template #extra>
          <a-button size="mini" type="outline" @click="bind(item)">
            {{ t["绑定"] }}
          </a-button>
        </template>
        <template #cover>
          <div class="text-center py-8" style="background-color: #f8f8f8">
            <a-image alt="暂无图片" :src="item.imgSrc" height="100px" />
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
        <a-divider class="my-12" />
        <a-popover
          trigger="click"
          position="bottom"
          :title="t['闪灯']"
          v-model:popup-visible="item.light"
        >
          <a-button
            @dblclick.stop=""
            @click="lightConfig.tagCode = item.tagCode"
            size="mini"
          >
            {{ t["闪灯"] }}
          </a-button>
          <template #content>
            <a-row style="width: 200px">
              <a-col>
                <a-space direction="vertical" size="medium">
                  <a-input-number
                    v-model="lightConfig.times"
                    :placeholder="t['闪灯次数']"
                  ></a-input-number>
                  <a-select
                    v-model="lightConfig.color"
                    :options="lightColor"
                    :placeholder="t['颜色']"
                    :field-names="{ label: 'title' }"
                  ></a-select>
                  <a-button @click="sendLight(item)">确定</a-button>
                </a-space>
              </a-col>
            </a-row>
          </template>
        </a-popover>
      </a-card>
    </div>
    <a-modal
      title="绑定下发"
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
import { getResult } from "@/utils/form";
import { updateFile } from "@/api/service/utils";
import { useUploadFile } from "@/utils/file";
import { isOnline } from "@/data/system/status";
import { lightColor } from "@/data/system/selection";
const tc = translate("公共模块");

const t = translate("绑定下发");
const showDispatchUI = ref(false);
const tagList = ref<Array<Tag>>([]);
const lightConfig = ref({
  times: 1,
  color: "0",
  tagCode: "",
});
const query = ref({
  tagCode: "",
  pageSize: 20,
  pageNum: 1,
  total: 0,
});

const hardwareVersion = ref([] as Array<string>);
const nextPage = () => {
  const pages = Math.ceil(query.value.total / 20);

  if (query.value.pageNum < pages) {
    tagList.value = [];
    query.value.pageNum += 1;
    getTagList();
  }
};
const prePage = () => {
  if (query.value.pageNum >= 2) {
    query.value.pageNum--;
    tagList.value = [];
    getTagList();
  }
};
onMounted(() => {
  getTagList();
});
/**
 * todo:绑定
 *
 * */
const bind = (item: Tag) => {
  showDispatchUI.value = true;
  form.value = item;
};
/**
 * todo:获取列表
 *
 * */
const getTagList = () => {
  listPriceTag(query.value).then((res) => {
    tagList.value = res.rows.filter((item) => {
      return item;
    });
    query.value.total = res.total;
  });
};
/**
 * todo: 升级固件
 *
 * */
const upgradeHardware = async () => {
  const file = await useUploadFile(".bin");
  const res = await updateFile(file, "/firmware/firmware/upload");
  getResult(res.data, null, null);
};

/**
 * todo: 闪灯
 *
 * */
const sendLight = (item: Tag) => {
  light(lightConfig.value).then((res) => {
    item.light = false;
    getResult(res, null, null);
  });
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
