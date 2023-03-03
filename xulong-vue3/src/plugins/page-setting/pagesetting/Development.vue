<template>
  <div class="development relative">
    <div class="my-2 text-999">
      <x-icon name="filetype-json"></x-icon>
      <span class="text-12"> 导出画布JSON </span>
    </div>
    <ul class="actions-list">
      <li
        class="flex justify-between align-center py-2 mb-1 pl-4"
        v-for="item in actionList"
      >
        <div class="text-12">{{ item.text }}</div>
        <div class="actions">
          <x-icon
            name="eye"
            v-tooltip.top="'查看'"
            @click="item.lookup()"
          ></x-icon>
          <x-icon
            name="cloud-download"
            v-tooltip.top="'下载'"
            @click="item.download()"
          ></x-icon>
        </div>
      </li>
    </ul>
    <hr class="my-4" />
    <ul class="icon-list">
      <li
        class="inline-flex flex-s"
        v-for="item in iconList"
        v-tooltip.bottom="item.desc"
        @click="item.event"
      >
        <i :class="['bi', `bi-${item.icon}`]"></i>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { showNotepad } from "@/plugins/notepad";
import { shapeList } from "@/store/static/shapes";
import { stageConfig } from "@/store/static/stage";
import { getUserInfo } from "@/store/utils/user";
import { downloadText } from "@/utils/utils";
import { nanoid } from "nanoid";
import { ref } from "vue";

let actionList = ref([
  {
    text: "所有JSON",
    lookup() {
      let json = {
        shapeList: shapeList.value,
        stage: stageConfig.value,
      };
      showNotepad("简单级记事本", JSON.stringify(json, null, 2));
    },
    download() {
      let json = {
        shapeList: shapeList.value,
        stage: stageConfig.value,
      };
      downloadText(JSON.stringify(json, null, 2), nanoid() + "json");
    },
  },
  {
    text: "画布JSON",
    lookup() {
      showNotepad("简单级记事本", JSON.stringify(stageConfig.value, null, 2));
    },
    download() {
      downloadText(
        JSON.stringify(stageConfig.value, null, 2),
        nanoid() + "json"
      );
    },
  },
  {
    text: "图形JSON",
    lookup() {
      showNotepad("简单级记事本", JSON.stringify(shapeList.value, null, 2));
    },
    download() {
      downloadText(JSON.stringify(shapeList.value, null, 2), nanoid() + "json");
    },
  },
]);
let iconList = ref([
  {
    icon: "eye",
    desc: "查看用户信息",
    event() {
      showNotepad("简单级记事本", JSON.stringify(getUserInfo(), null, 2));
    },
  },
]);
</script>

<style lang="scss" scoped>
ul.actions-list {
  li {
    background-color: #f8f8f8;
    padding: 0 8px;
    border-radius: 4px;
    height: 32px;
    cursor: pointer;
    .actions {
      display: none;
    }
    &:hover {
      background-color: $warning;
      color: white;
      .actions {
        display: initial;
      }
    }
  }
}
ul.icon-list {
  li {
    width: 32px;
    height: 32px;
    background-color: #eee;
    border-radius: 4px;
    cursor: pointer;
    &:hover {
      background-color: $warning;
      color: white;
    }
  }
}
</style>
