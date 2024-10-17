<template>
  <div>
    <a-modal
      v-model:visible="showBatchUpdate"
      :title="t['批量更新']"
      class="update-excel"
      width="700px"
      :footer="false"
    >
      <div class="card-list">
        <a-card
          v-for="item in list"
          v-show="item.auth"
          :key="item.title"
          :title="t[item.title]"
          class="w-100"
        >
          <div class="text-12 text-444 desc">
            {{ t[item.desc] }}
          </div>
          <div class="flex justify-between align-center h-100">
            <a-button type="outline" @click.stop="item.upload">
              {{ t["更新"] }}
            </a-button>
            <a-button type="primary" @click.stop="item.download">
              {{ t["下载模板"] }}
            </a-button>
          </div>
        </a-card>
      </div>
    </a-modal>
    <a-modal v-model:visible="resultModel" title="结果">
      <UploadResult v-bind="batchAddTagResult" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { fileTemplate, updateFile } from "@/api/service/utils";
import translate from "@/hook/useTranslate";
import { getUserInfo } from "@/store/modules/user/utils";
import { useUploadFile } from "@/utils/file";
import UploadResult from "@/views/admin/components/UploadResult.vue";
import { Message } from "@arco-design/web-vue";
import { ref } from "vue";
import { showBatchUpdate } from "./bus";

const resultModel = ref(false);
const batchAddTagResult = ref();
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
  return !!userInfo?.admin;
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
const list: Types[] = [
  {
    title: "批量绑定LCD",
    desc: "同时绑定一批(商品,模板,标签),且更新标签",
    type: 0,
    async download() {
      await fileTemplate("/media/device/xlsx");
      Message.success("success");
    },
    url: "/priceTag/priceTag/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const { data } = await updateFile(file, "/media/device/xlsx", "0");
      getResult(data);
    },
    auth: true
  },
  {
    title: "标签批量新增",
    desc: "录入一批标签到系统",
    type: 0,
    async download() {
      await fileTemplate("/priceTag/priceTag/warehouse/xlsx");
      Message.success("success");
    },
    url: "/priceTag/priceTag/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const { data } = await updateFile(file, "/priceTag/priceTag/warehouse/xlsx", "0");
      resultModel.value = true;
      batchAddTagResult.value = data.data;
    },
    auth: getAuth()
  },
  {
    title: "标签批量绑定",
    type: 0,
    desc: `同时绑定一批(商品,模板,标签),且更新标签`,
    async download() {
      await fileTemplate("/priceTag/priceTag/xlsx");
      Message.success("success");
    },
    url: "/priceTag/priceTag/xlsx",
    async upload() {
      const file = await useUploadFile(".xls,.xlsx");
      const result = await updateFile(file, "/priceTag/priceTag/xlsx");
      getResult(result.data);
    },
    auth: true
  },
  {
    title: "商品批量添加",
    type: 0,
    desc: "录入一批商品到系统",
    async download() {
      await fileTemplate("/goods/goods/xlsx", {
        type: "0"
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
        type: "1"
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
.card-list {
  display: grid;
  grid-template-columns: 0.5fr 0.5fr;
  gap: 20px;
  place-items: center;
}
.desc {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3; /* 指定显示的行数 */
  min-height: 60px;
  -webkit-box-orient: vertical;
  background-color: #f5f2f3;
  padding: 8px;
  border-radius: 4px;
  margin-bottom: 12px;
}
</style>
