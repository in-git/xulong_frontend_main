<template>
  <div class="update-excel flex-s flex" v-show="showExcel">
    <div class="inner flex flex-col">
      <div class="flex justify-between align-center py-8">
        <div class="text-666">{{ t["批量更新"] }}</div>
        <a-button size="mini" shape="circle" @click="showExcel = false">
          <IconClose />
        </a-button>
      </div>
      <div class="flex-1">
        <div class="flex gc-8 flex-s h-100 flex-wrap gr-8">
          <div
            class="gc-4 card flex flex-col"
            v-for="item in list"
            :key="item.title"
            :class="{ active: item.type === current }"
          >
            <div class="flex gc-2 flex-col">
              <div>
                <div class="text-16">{{ t[item.title] }}</div>
              </div>
              <a-tooltip :content="item.desc">
                <div class="text-12 text-999 my-4 desc">
                  {{ t[item.desc] }}
                </div>
              </a-tooltip>
            </div>
            <ADivider class="my-4" />
            <div class="flex justify-between align-center h-100">
              <a-link @click.stop="item.download">
                <div class="text-666">{{ t["下载模板"] }} <IconDownload /></div>
              </a-link>
              <ADivider :direction="'vertical'" />
              <a-link @click.stop="item.upload">
                <div>{{ t["更新"] }} <IconUpload /></div>
              </a-link>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { fileTemplate, updateFile } from "@/api/service/utils";
import { Message } from "@arco-design/web-vue";
import { ref } from "vue";
import { showExcel } from "./bus";

import { useUploadFile } from "@/utils/file";
import { getResult } from "@/utils/form";
import translate from "@/hook/useTranslate";

type Types = {
  title: string;
  type: number;
  download: any;
  upload: any;
  desc: string;
  url: string;
};

const t = translate("系统主页");
const current = ref();
const list: Types[] = [
  {
    title: "标签批量新增",
    desc: "录入一批标签到系统",
    type: 0,
    download() {
      fileTemplate("/priceTag/priceTag/xlsx", 0);
      Message.success("操作成功");
    },
    url: "/priceTag/priceTag/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const result = await updateFile(file, "/priceTag/priceTag/xlsx", "0");
      console.log(result.data);

      getResult(result.data, null, null);
    },
  },
  {
    title: "标签批量绑定",
    type: 0,
    desc: `
    同时绑定一批(商品,模板,标签),且更新标签同时绑定一批(商品,模板,标签),且更新标签同时绑定一批(商品,模板,标签),且更新标签同时绑定一批(商品,模板,标签),且更新标签同时绑定一批(商品,模板,标签),且更新标签
    `,
    download() {
      fileTemplate("/priceTag/priceTag/xlsx", 1);
      Message.success("操作成功");
    },
    url: "/priceTag/priceTag/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const result = await updateFile(file, "/priceTag/priceTag/xlsx", "1");
      getResult(result.data, null, null);
    },
  },
  {
    title: "商品批量添加",
    type: 0,
    desc: "录入一批商品到系统",
    download() {
      fileTemplate("/goods/goods/xlsx", 0);
      Message.success("操作成功");
    },
    url: "/goods/goods/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const result = await updateFile(file, "/goods/goods/xlsx", "0");
      getResult(result.data, null, null);
    },
  },
  {
    title: "商品批量改价",
    type: 0,
    desc: "修改一批商品价格,且更新标签",
    download() {
      fileTemplate("/goods/goods/xlsx", 1);
      Message.success("操作成功");
    },
    url: "/goods/goods/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const result = await updateFile(file, "/goods/goods/xlsx", "1");
      getResult(result.data, null, null);
    },
  },
];
</script>

<style lang="scss" scoped>
.update-excel {
  position: fixed;
  background-color: #3333336b;
  width: 100vw;
  z-index: 100;
  height: 100vh;

  top: 0;
  left: 0;
  .inner {
    width: 660px;
    background-color: white;
    border-radius: 8px;
    padding:  12px;
  }
  .card {
    border: 1px solid #eee;
    padding: 16px 12px;
    border-radius: 8px;
    width: 280px;
    .desc {
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 5; /* 指定显示的行数 */
      min-height: 60px;
      -webkit-box-orient: vertical;
    }
  }
  .active {
    border-color: #505251;
    color: #505251;
  }
}
</style>
