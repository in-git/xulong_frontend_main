<template>
  <div class="development relative">
    <div class="my-2 text-12 text-999">
      <x-icon name="filetype-json"></x-icon> 导出画布JSON
    </div>
    <ul class="actions-list">
      <li
        class="flex justify-between align-center py-2 mb-1"
        v-for="item in actionList"
      >
        <div class="text-12">{{ item.text }}</div>
        <div class="actions">
          <x-icon
            name="eye"
            v-tooltip.top="'查看'"
            @click="lookup(item)"
          ></x-icon>
          <x-icon
            name="cloud-download"
            v-tooltip.top="'下载'"
            @click="download(item)"
          ></x-icon>
        </div>
      </li>
    </ul>
    <hr class="my-4" />
    <ul class="icon-list">
      <li class="inline-flex flex-s">
        <i class="bi bi-eye"></i>
      </li>
    </ul>
    <Teleport to="body">
      <!-- 记事本 -->
      <div class="notepad flex flex-col" v-if="notepad.show" v-draggable="true">
        <div
          class="p-2 notepad-header flex justify-between align-center"
          data-drag
        >
          <div><x-icon name="book" color="var(--warning)"></x-icon>便捷记事本</div>
          <div @click="notepad.show = false">
            <x-icon pointer bg name="x-lg"></x-icon>
          </div>
        </div>
        <pre
          class="flex-1 p-2 notepad-content"
          contenteditable="true"
          v-html="notepad.content"
        ></pre>
      </div>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { shapeList } from "@/store/static/shapes";
import { stageConfig } from "@/store/static/stage";
import { downloadText } from "@/utils/utils";
import { nanoid } from "nanoid";
import { ref } from "vue";

const notepad = ref({
  show: false,
  content: "",
});
let actionList = ref([
  {
    text: "所有JSON",
    json: {
      shapeList: shapeList.value,
      stage: stageConfig.value,
    },
  },
  {
    text: "画布JSON",
    json: {
      stage: stageConfig.value,
    },
  },
  {
    text: "图形JSON",
    json: {
      shapeList: shapeList.value,
    },
  },
]);
/* 打开记事本 */
function lookup(item: any) {
  notepad.value.show = true;
  console.log(item);

  notepad.value.content = JSON.stringify(item.json, null, 2);
  console.log("", notepad.value.content);
}
function download(item: any) {
  downloadText(JSON.stringify(item.json, null, 2), nanoid());
}
let iconList = ref([
  {
    icon: "eye",
    desc: "查看",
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
    overflow: hidden;
    cursor: pointer;
    &:hover {
      background-color: $warning;
      color: white;
    }
  }
}
.notepad {
  position: fixed;
  z-index: 40;
  width: 400px;
  height: 600px;
  box-shadow: $shadow;
  top: 100px;
  right: 20%;
  border-radius: $radius-small;
  background-color: white;

  .notepad-header {
    border-bottom: 1px solid #999;
    background-color: #333;
    color: white;
    border-top-right-radius: $radius-small; ;
    border-top-left-radius: $radius-small; ;
  }
  .notepad-content {
    outline: none;
    overflow-y: scroll;
  }
}
</style>
