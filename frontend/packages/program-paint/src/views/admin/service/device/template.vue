<template>
  <div class="template-list">
    <a-card>
      <template #title>
        <div class="card-header">
          <span>{{ t['模板列表'] }}</span> <a-tag>{{ form.resolutionDesc }}</a-tag>
          <a-tag>
            {{ query.pageNum }}/{{ Math.ceil(query.total / query.pageSize) }}
          </a-tag>
        </div>
      </template>
      <template #extra>
        <a-button-group size="mini">
          <a-button @click="prePage">
            <icon-left />
            {{ t["上一页"] }}
          </a-button>
          <a-button type="primary" @click="nextPage">
            {{ t["下一页"] }}
            <icon-right />
          </a-button>
        </a-button-group>
      </template>
      <a-spin :loading="loading" class="w-100 h-100">
        <ul class="grid-list" v-if="templateList.length">
          <li
            v-for="item in templateList"
            class="cursor-pointer p-4"
            :class="{ active: form.templateId === item.templateId }"
            @click="selectItem(item)"
          >
            <a-image
              alt="图片缺失"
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
import { listTemplate } from "@/api/service/template/template";
import { ITemplate } from "@/api/service/template/types";
import { ref } from "vue";
import { form } from "./form";
import { clickTplPreviewWithGoods } from "@/api/service/device/device";
import { Message } from "@arco-design/web-vue";
import { watch } from "vue";
import translate from "@/hook/useTranslate";
const t = translate("绑定下发");
const templateList = ref<Array<ITemplate>>([]);
const loading = ref(true);
const query = ref({
  pageSize: 20,
  templateId: "",
  pageNum: 1,
  total: 0,
  templateResolution: "",
});
watch(form, () => {
  query.value.templateResolution = form.value.tagResolution ?? "";
  getList();
});
const getList = () => {
  loading.value = true;
  console.log(query.value);

  listTemplate(query.value).then((res) => {
    templateList.value = res.rows;
    query.value.total = res.total;
    loading.value = false;
  });
};
const prePage = () => {
  if (query.value.pageNum >= 2) {
    query.value.pageNum--;
    templateList.value = [];
    getList();
  }
};
const nextPage = () => {
  const pages = Math.ceil(query.value.total / query.value.pageSize);
  console.log(pages > query.value.pageNum);

  if (query.value.pageNum < pages) {
    templateList.value = [];
    query.value.pageNum++;
    getList();
  }
};
/**
 * todo:
 *
 * */
const selectItem = (item: ITemplate) => {
  form.value.templateId = item.templateId;
  console.log(form.value.goodsId);

  if (!form.value.goodsId) {
    Message.info("请选择商品");
    return;
  }
  clickTplPreviewWithGoods(form.value).then((res) => {
    form.value.imgSrc = res.data;
    console.log(form.value.imgSrc);
  });
};
</script>

<style lang="scss" scoped>
.template-list {
  .card-header {
    position: sticky;
    top: 0;
  }
  .empty {
    height: calc(100vh - 190px);
  }
  .grid-list {
    height: calc(100vh - 190px);
    overflow-y: auto;
    width: fit-content;
    display: grid;
    grid-template-columns: repeat(2, 200px);
    grid-template-rows: repeat(2, 100px);
    column-gap: 20px;
    row-gap: 20px;
  }
  li.active,
  li:hover {
    border: 1px dashed rgb(var(--primary-6));
    ::v-deep(.arco-image) {
      filter: opacity(1) !important;
    }
  }
  li {
    height: fit-content;
    border: 1px solid transparent;
    ::v-deep(.arco-image) {
      filter: grayscale(100%) !important;
    }
  }
}
</style>
