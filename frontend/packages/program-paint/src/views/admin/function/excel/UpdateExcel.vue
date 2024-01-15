<template>
  <div v-show="showExcel" class="update-excel flex-s flex">
    <div class="inner flex flex-col">
      <div class="mb-12 flex justify-between">
        <div class="text-center text-bold">
          {{ t["批量更新"] }}
        </div>
        <div>
          <div class="close" @click="showExcel = false">
            <IconClose :size="16" />
          </div>
        </div>
      </div>
      <a-divider></a-divider>
      <div class="flex-1">
        <div class="card-list">
          <div
            v-for="item in list"
            v-show="item.auth"
            :key="item.title"
            class="gc-4 card flex flex-col gr-12"
            :class="{ active: item.type === current }"
          >
            <div>
              <div class="text-16 text-bold">{{ t[item.title] }}</div>
            </div>
            <div class="text-12 text-444 desc">
              {{ t[item.desc] }}
            </div>
            <div class="flex justify-between align-center h-100">
              <div class="button upload" @click.stop="item.upload">
                {{ t["更新"] }}
              </div>
              <div class="button download" @click.stop="item.download">
                {{ t["下载模板"] }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <a-modal v-model:visible="visible">
      <Result v-bind="uploadResult"></Result>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { fileTemplate, updateFile } from "@/api/service/utils";
import { Message } from "@arco-design/web-vue";
import { ref } from "vue";

import Result from "@/components/result/Result.vue";
import { ExcelResult } from "@/components/result/types";
import translate from "@/hook/useTranslate";
import { getUserInfo } from "@/store/modules/user/utils";
import { useUploadFile } from "@/utils/file";
import { showExcel } from "./bus";

const uploadResult = ref<ExcelResult>({
  suc: 0,
  sum: 0,
  unknown: 0,
  exists: 0,
  tips: []
});

const visible = ref(false);

type Types = {
  title: string;
  type: number;
  download: any;
  upload: any;
  desc: string;
  url: string;
  auth: boolean;
};
const getAuth = () => {
  const userInfo = getUserInfo();
  return !!userInfo.admin;
};
const t = translate("系统主页");
const getResult = (result: any) => {
  if (result.code === 200) {
    const { msg } = result;
    Message.info(`${msg}`);
  } else {
    Message.warning(result.msg);
  }
};
const current = ref();
const list: Types[] = [
  {
    title: "标签批量新增",
    desc: "录入一批标签到系统",
    type: 0,
    async download() {
      await fileTemplate("/priceTag/priceTag/warehouse/xlsx", {
        type: 0
      });
      Message.success("success");
    },
    url: "/priceTag/priceTag/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const { data } = await updateFile(file, "/priceTag/priceTag/warehouse/xlsx", "0");
      getResult(data);
      console.log(data.data);

      visible.value = true;
      uploadResult.value = data.data as any;
    },
    auth: getAuth()
  },
  {
    title: "标签批量绑定",
    type: 0,
    desc: `同时绑定一批(商品,模板,标签),且更新标签`,
    async download() {
      await fileTemplate("/priceTag/priceTag/xlsx", {
        type: 1
      });
      Message.success("success");
    },
    url: "/priceTag/priceTag/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const result = await updateFile(file, "/priceTag/priceTag/xlsx", "1");
      getResult(result.data);
    },
    auth: true
  },
  {
    title: "商品批量添加",
    type: 0,
    desc: "录入一批商品到系统",
    download() {
      fileTemplate("/goods/goods/xlsx", {
        type: 0
      });
      Message.success("success");
    },
    url: "/goods/goods/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const result = await updateFile(file, "/goods/goods/xlsx", "0");
      getResult(result.data);
    },
    auth: true
  },
  {
    title: "商品批量改价",
    type: 0,
    desc: "修改一批商品价格,且更新标签",
    async download() {
      await fileTemplate("/goods/goods/xlsx", {
        type: 1
      });
      Message.success("success");
    },
    url: "/goods/goods/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const result = await updateFile(file, "/goods/goods/xlsx", "1");
      getResult(result.data);
    },
    auth: true
  }
];
</script>

<style lang="scss" scoped>
@import "./style";
</style>
