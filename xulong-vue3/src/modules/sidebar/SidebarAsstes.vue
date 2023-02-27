<template>
  <div class="sidebar-asstes">
    <div class="sidebar-header px-2 x-header">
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
        <!-- <div class="template-info flex justify-between w-100">
          <div>{{ item.templateName }}</div>
          <div class="text-12 text-999">
            {{ item.resolutionDesc }}
          </div>
        </div> -->
        <div class="p-5 image flex flex-s">
          <img :src="item.imgSrc" class="w-100" alt="" />
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template";
import { onMounted, ref } from "vue";
/* 模板数据 */
const templateList = ref([] as any);
/* 激活项 */
const active = ref(-1);

onMounted(async () => {
  var list = await listTemplate();
  templateList.value = list.rows;
  console.log(templateList.value);
});

function selectItem(item: any, key: number) {
  active.value = key;
}
</script>

<style lang="scss" scoped>
.sidebar-asstes {
  height: calc(100vh - 100px);
  overflow-y: auto;
  background-color: #eee;
  li {
    border-radius: $radius-small;

    &:hover {
      background-color: #eee;
      cursor: pointer;
    }
    .image {
      background-color: white;
      height: 100px;
      width: 200px;
      border-radius: $radius-small;
      img {
        object-fit: cover;

      }
    }
  }
  li.active {
    background-color: $primary;
    font-weight: bold;
    div {
      color: black;
    }
  }
  .actions {
    right: 10px;
  }
  .template-info {
    line-height: 20px;
  }
  .sidebar-header {
    position: sticky;
    top: 0;
    background-color: white;
    z-index: 10;
  }
}
</style>
