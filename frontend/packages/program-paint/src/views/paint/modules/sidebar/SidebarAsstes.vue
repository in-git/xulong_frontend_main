<template>
  <div class="sidebar-asstes relative">
    <div
      class="sidebar-header flex pb-8 px-16 border-bottom align-center justify-between"
    >
      <span class="flex align-center mr-2">
        <x-icon name="list"></x-icon>
        <span class="text-12 text-999">
          模板列表 [ {{ templateTabel.rows.length }}/{{ templateTabel.total }} ]
        </span>
      </span>
      <div class="flex">
        <!-- 搜索列表 -->
        <div v-if="!searchMode" class="flex relative">
          <x-icon name="search" pointer bg @click="searchMode = true"></x-icon>
          <x-icon
            name="grid-3x3"
            v-tooltip.left="'切换显示模式'"
            pointer
            bg
            @click="viewMode = !viewMode"
          ></x-icon>
        </div>

        <SearchTemplate @onSearch="onSearch" v-else />
      </div>
    </div>
    <ul class="pl-4 mt-8 template-list">
      <li
        v-for="(item, key) in templateTabel.rows"
        class="text-12 px-16 mb-1 flex py-1 justify-between align-center relative flex-col"
        :class="[{ active: key === active }]"
        @click="selectItem(item, key)"
        @mouseenter="item.showAcions = true"
        @mouseleave="item.showAcions = false"
      >
        <!-- 文本模式 -->
        <div class="text-mode">
          <div class="flex justify-between text-item">
            <div class="text-bold" v-ellipsis>{{ item.templateName }}</div>
            <div>{{ item.resolutionDesc }}</div>
          </div>
          <hr />
          <div class="image flex flex-s" v-if="viewMode">
            <img draggable="false" :src="item.imgSrc" class="w-100" alt="" />
          </div>
          <div class="text-detail" v-else>
            <ul>
              <li class="flex justify-between" v-for="info in infoMap">
                <div class="text-999">
                  <x-icon :name="info.icon" class="mr-1"></x-icon>
                  <span class="text-12">{{ info.text }}</span>
                </div>
                <div class="text-12 text-333">{{ item[info.key] }}</div>
              </li>
            </ul>
          </div>
        </div>
      </li>
    </ul>
    <div
      class="px-16 load-more text-999 cursor-pointer"
      v-if="templateTabel.total > templateTabel.rows.length"
      @click="loadMore"
    >
      <span>加载更多</span>
      <x-icon name="cloud-arrow-down"></x-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import {  listTemplate } from "@/api/service/template/template";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";
import { setTemplateInfo,  } from "@/plugins/template-info";
import { onMounted, ref } from "vue";
import SearchTemplate from "./SearchTemplate.vue";
import { ITemplate } from '@/api/service/template/types';
let infoMap = ref([
  {
    key: "templateColor",
    text: "价签颜色",
    icon: "palette",
  },
  {
    key: "resolutionWidth",
    text: "价签宽度",
    icon: "chevron-expand",
  },
  {
    key: "resolutionHeight",
    text: "价签高度",
    icon: "arrows-angle-expand",
  },
  {
    key: "resolutionDesc",
    text: "价签尺寸",
    icon: "textarea-resize",
  },
]);
const viewMode = ref(false);
/* 模板数据 */
const templateTabel = ref({
  rows: [] as Array<any>,
  total: 0,
  code: 200,
  msg: "",
});
const queryParam = ref<IQueryParams>({
  pageSize: 10,
  pageNum: 1,
  templateName: "",
});
/* 激活项 */
const active = ref(-1);
const searchMode = ref(false);
/**
 * todo: 加载模板
 *
 * */
const loadTemplate = async () => {
  var result: ITableResponse<ITemplate> = await listTemplate(queryParam.value);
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
  setTemplateInfo(item);
}
/**
 * todo: 搜索
 *
 * */
const onSearch = (rows: Array<any>) => {
  templateTabel.value.rows = rows;
  searchMode.value = !searchMode.value;
};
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
    grid-template-columns: repeat(auto-fill, minmax(170px, 1fr));
    li {
      border-radius: $radius-small;
      border: 1px solid transparent;
      width: 100%;
      background-color: white;
      &:hover {
        background-color: white;
        cursor: pointer;
      }
      .image {
        height: fit-content;
        width: 100%;
        border: 1px solid transparent;
        img {
          object-fit: cover;
          width: 90%;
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
    height: 32px;
    line-height: 24px;
  }

  .load-more {
    background-color: white;
    text-align: center;
    padding: 8px;
  }
  /* 文本模式 */
  .text-mode {
    width: 100%;
    padding: 4px 8px;
    background-color: #f8f8f8;

    padding: 8px;
    .text-item {
      padding: 0 4px;
    }
    .text-detail {
      background-color: white;
      padding: 4px 4px;
      border-radius: $radius-small;
      li {
        padding: 0 8px;
        line-height: 20px;
        margin-bottom: 4px;
      }
    }
  }
}
</style>
