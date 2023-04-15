<template>
  <div class="template-list">
    <a-card>
      <template #title>
        <div class="card-header">
          模板列表 <a-tag>{{ form.resolutionDesc }}</a-tag>
        </div>
      </template>
      <template #extra>
        <a-button-group size="mini">
          <a-button>
            <icon-left />
            上一页
          </a-button>
          <a-button type="primary">
            下一页
            <icon-right />
          </a-button>
        </a-button-group>
      </template>
      <ul class="grid-list">
        <li
          v-for="item in templateList"
          class="cursor-pointer p-4"
          :class="{ active: form.templateId === item.templateId }"
          @click="selectItem(item)"
        >
          <a-image
            alt="dessert"
            :src="item.imgSrc"
            width="100%"
            height="100px"
            :preview="false"
            :description="item.templateName"
          >
          </a-image>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { ITemplate } from "@/api/service/template/types";
import { watch } from "vue";
import { ref } from "vue";
import { form } from "./form";
import { clickTplPreviewWithGoods } from "@/api/service/device/device";
import { Message } from "@arco-design/web-vue";

const templateList = ref<Array<ITemplate>>([]);

watch(
  form,
  () => {
    listTemplate({
      pageSize: 20,
      templateId: form.value.templateId,
    }).then((res) => {
      templateList.value = res.rows;
    });
  },
  { immediate: true }
);
/**
 * todo:
 *
 * */
const selectItem = (item: ITemplate) => {
  form.value.templateId = item.templateId;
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

  .grid-list {
    height: calc(100vh - 190px);
    overflow-y: auto;
    width: fit-content;
    display: grid;
    grid-template-columns: repeat(2, 200px);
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
    ::v-deep(.arco-image) {
      filter: grayscale(100%) !important;
    }
    border: 1px solid transparent;
  }
}
</style>
