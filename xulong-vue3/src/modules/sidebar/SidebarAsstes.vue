<template>
  <div class="sidebar-asstes relative">
    <div class="sidebar-header flex pb-2 px-2 border-bottom align-center">
      <x-icon name="list"></x-icon>
      <span class="text-12 text-999">
        模板列表 [ {{ templateTabel.rows.length }}/{{ templateTabel.total }} ]
      </span>
    </div>
    <ul class="pl-2 mt-2 template-list">
      <li
        v-for="(item, key) in templateTabel.rows"
        class="text-12 px-2 mb-1 flex py-1 justify-between align-center relative flex-col"
        :class="[{ active: key === active }]"
        @click="selectItem(item, key)"
        @mouseenter="item.showAcions = true"
        @mouseleave="item.showAcions = false"
      >
        <div class="p-3 image flex flex-s">
          <img draggable="false" :src="item.imgSrc" class="w-100" alt="" />
        </div>
      </li>
    </ul>
    <div
      class="px-2 load-more text-999 cursor-pointer"
      v-if="templateTabel.total > templateTabel.rows.length"
      @click="loadMore"
    >
      <span>加载更多</span>
      <x-icon name="cloud-arrow-down"></x-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getTemplate, listTemplate } from "@/api/service/template";
import { IQueryParams, ITableResponse } from "@/interface/IAxios";
import { setTemplateInfo, templateInfoConfig } from "@/plugins/template-info";
import { onMounted, ref } from "vue";
/* 模板数据 */
const templateTabel = ref<ITableResponse>({
  rows: [] as any,
  total: 0,
  code: 200,
  msg: "",
});
const queryParam = ref<IQueryParams>({
  pageSize: 10,
  pageNum: 1,
});
/* 激活项 */
const active = ref(-1);

/**
 * todo: 加载模板
 *
 * */
const loadTemplate = async () => {
  var result: ITableResponse = await listTemplate(queryParam.value);
  if (!result.rows) return;
  result.rows.forEach((item) => {
    templateTabel.value.rows.push(item);
  });
  templateTabel.value.total = result.total;
};
onMounted(() => {
  loadTemplate();
});

/**
 * todo: 加载更多
 *
 * */
const loadMore = () => {
  if (!queryParam.value.pageNum) return;
  var size = Math.ceil(templateTabel.value.total / queryParam.value.pageNum);
  if (queryParam.value.pageNum <= size) {
    queryParam.value.pageNum++;
    loadTemplate();
  }
};
async function selectItem(item: any, key: number) {
  setTemplateInfo(item.templateId);
}
</script>

<style lang="scss" scoped>
.sidebar-asstes {
  height: calc(100vh - 100px);
  overflow-y: auto;
  line-height: initial;
  background-color: #eee;
  width: 100%;
  transition: opacity 0.1s;

  .template-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    li {
      border-radius: $radius-small;
      border: 1px solid transparent;
      width: 100%;
      &:hover {
        background-color: #eee;
        cursor: pointer;
      }
      .image {
        background-color: white;
        height: 100px;
        width: 100%;
        border-radius: $radius-small;
        border: 1px solid transparent;
        img {
          object-fit: contain;
          height: 100%;
        }
      }
    }
    li.active {
      border: 1px solid $primary;
      background-color: $primary;
    }
  }

  .sidebar-header {
    position: sticky;
    top: 0;
    background-color: white;
    z-index: 10;
  }

  .load-more {
    background-color: white;
    text-align: center;
    padding: 8px;
  }
}
</style>
