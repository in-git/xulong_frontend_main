<template>
  <div>
    <div class="p-16 flex justify-between tag-header">
      <div class="text-14 text-bold">下发列表</div>
      <div>
        <a-input-search
          button-text="搜索"
          search-button
          @search="getTagList"
          v-model="query.templateName"
        />
      </div>
      <a-button-group>
        <a-button>
          <icon-left />
          Prev
        </a-button>
        <a-button type="primary">
          Next
          <icon-right />
        </a-button>
      </a-button-group>
    </div>
    <div class="grid tag-container mt-16">
      <a-card
        hoverable
        :title="item.templateName || '无标题'"
        v-for="(item, key) in tagList"
        :key="key"
      >
        <template #extra>
          <a-button size="mini" type="primary" @click="bind(item)"
            >绑定</a-button
          >
        </template>
        <template #cover>
          <div class="text-center py-8">
            <a-image alt="dessert" :src="item.imgSrc" height="100px" />
          </div>
        </template>
        <template #actions>
          <a-button>下发</a-button>
        </template>
        <a-card-meta>
          <template #description>
            ID:<a-tag>{{ item.tagCode }}</a-tag>
          </template>
        </a-card-meta>
      </a-card>
    </div>
    <a-modal
      title="绑定下发"
      v-model:visible="showDispatchUI"
      fullscreen
      :footer="false"
      body-class="h-100"
    >
      <Dispatch :tag="form" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { listPriceTag } from "@/api/service/priceTag/priceTag";
import { Tag } from "@/api/service/priceTag/types";
import { IQueryParams } from "@/interface/http/IAxios";
import { onMounted } from "vue";
import { ref } from "vue";
import Dispatch from "./dispatch.vue";
import { form } from "./form";

const showDispatchUI = ref(false);
const tagList = ref<Array<Tag>>([]);
const query = ref<Partial<Tag | IQueryParams>>({
  templateName: "",
  pageSize: 20,
});
onMounted(() => {
  getTagList();
});
/**
 * todo:
 *
 * */
const bind = (item: Tag) => {
  showDispatchUI.value = true;
};
/**
 * todo:获取列表
 *
 * */
const getTagList = () => {
  listPriceTag(query.value).then((res) => {
    tagList.value = res.rows;
  });
};
</script>

<style lang="scss" scoped>
.tag-container {
  grid-template-columns: repeat(auto-fit, minmax(15%, 300px));
  column-gap: 20px;
  justify-content: space-evenly;
  row-gap: 20px;
}
.tag-header {
  box-shadow: 0 0 25px #80808062;
  position: sticky;
  top: 64px;
  z-index: 10;
  background-color: white;
}
</style>
