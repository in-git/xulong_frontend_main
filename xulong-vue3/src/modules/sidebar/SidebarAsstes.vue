<template>
  <div class="sidebar-asstes relative">
    <div class="sidebar-header pb-2 px-2 x-header">
      <x-icon name="list"></x-icon>
      <span class="text-12 text-999">模板列表</span>
    </div>
    <ul class="pl-2 mt-2">
      <li
        v-for="(item, key) in templateList"
        class="text-12 px-4 mb-1 flex py-1 justify-between align-center relative flex-col"
        :class="[{ active: key === active }]"
        @click="selectItem(item, key)"
        @mouseenter="item.showAcions = true"
        @mouseleave="item.showAcions = false"
      >
        <div class="p-3 image flex flex-s">
          <img :src="item.imgSrc" class="w-100" alt="" />
        </div>
      </li>
    </ul>

    <!--弹出面板 -->
    <div class="template-info" v-draggable="true" v-if="templateInfo.show">
      <div
        data-drag
        class="title px-4 py-2 text-bold text-16 x-header flex align-center justify-between"
      >
        <div>
          <span>{{ templateInfo.title }}</span>
          <span class="tags ml-2">{{ templateInfo.info.resolutionDesc }}</span>
        </div>
        <x-icon name="x-lg" bg pointer></x-icon>
      </div>
      <div class="px-2 image my-4 flex flex-s">
        <img :src="templateInfo.image" alt="" />
      </div>
      <hr />
      <div class="px-2 actions flex justify-between align-center">
        <div class="flex gc-2">
          <div class="icon-list flex gc-2">
            <x-icon pointer name="chevron-compact-right" size="16px"></x-icon>
            <x-icon pointer name="upload" size="16px"></x-icon>
            <x-icon pointer name="chevron-expand" size="16px"></x-icon>
          </div>
        </div>

        <div>
          <x-button primary>选择模板</x-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template";
import { onMounted, ref } from "vue";
/* 模板数据 */
const templateList = ref([] as any);
/* 激活项 */
const active = ref(-1);

const templateInfo = ref({
  title: "",
  image: "",
  show: false,
  info: {} as any,
});

onMounted(async () => {
  var list = await listTemplate();
  templateList.value = list.rows;
});

function selectItem(item: any, key: number) {
  active.value = key;
  templateInfo.value.image = item.imgSrc;
  templateInfo.value.title = item.templateName;
  templateInfo.value.show = true;
  templateInfo.value.info = item;
}
</script>

<style lang="scss" scoped>
.sidebar-asstes {
  height: calc(100vh - 100px);
  overflow-y: auto;
  line-height: initial;
  background-color: #eee;
  width: 100%;
  overflow-x: hidden;
  li {
    border-radius: $radius-small;
    width: 100%;
    &:hover {
      background-color: #eee;
      cursor: pointer;
    }
    .image {
      background-color: white;
      height: 100px;
      width: 200px;
      border-radius: $radius-small;
      border: 1px solid transparent;
      img {
        object-fit: contain;
        height: 100%;
      }
    }
  }
  li.active {
    .image {
      border-color: $primary;
    }
  }

  .template-info {
    left: 80%;
    position: fixed;
    background-color: white;
    border: 1px solid #eee;
    box-shadow: $shadow;
    top: 120px;
    width: 400px;
    left: 24%;
    z-index: 40;
    white-space: initial;
    border-radius: $radius-small;
    .content {
      background-color: white;
    }
    .image {
      width: 100%;
      height: 180px;

      img {
        width: 80%;
        object-fit: contain;
      }
    }
  }
  .sidebar-header {
    position: sticky;
    top: 0;
    background-color: white;
    z-index: 10;
  }
  .actions {
    padding: 10px 0;
    .icon-list {
      background-color: #f8f8f8;
      padding: 4px 16px;
      border-radius: $radius-small;
    }
  }
  .tags {
    background-color: #333;
    color: white;
    border-radius: 2px;
    padding: 0 6px;
    line-height: 14px;
    font-size: 12px;
  }
}
</style>
