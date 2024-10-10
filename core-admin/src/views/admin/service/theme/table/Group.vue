<template>
  <div v-if="visible" class="modal flex flex-s">
    <a-card class="inner" :body-style="{ height: '100%' }">
      <template #title>
        {{ data.name }}
      </template>
      <template #extra>
        <a-button @click="visible = false"> <IconClose /> </a-button>
      </template>
      <div class="flex list g-8 flex-col">
        <div>
          <ul class="flex gap-4 justify-between">
            <li
              v-for="item in data.items"
              :key="item.themeId"
              class="relative"
              :class="{ active: current?.themeId === item.themeId }"
              @click="selectItem(item)"
            >
              <a-card>
                <template #cover>
                  <img :src="item.imgSrc" height="120" />
                </template>
                <a-card-meta :title="item.themeName"> </a-card-meta>
              </a-card>
            </li>
          </ul>
        </div>
        <div class="flex-1 flex flex-s bg-gray-50 p-12 relative">
          <a-button-group
            v-if="query.scope !== ENUM_DATA_SCOPE.COMMON"
            class="absolute bottom-4 right-4 flex gap-8"
          >
            <a-button @click="editItem">
              {{ tc["编辑"] }}
            </a-button>
            <a-button type="primary" @click="drawItem">
              {{ tc["绘制"] }}
            </a-button>

            <a-button status="danger" @click.stop="del">
              {{ tc["删除"] }}
            </a-button>
          </a-button-group>
          <img :src="current?.imgSrc" style="width: 300px" class="image" />
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { LcdGroup, LcdTheme } from "@/api/service/theme/types";
import translate from "@/hook/useTranslate";
import { ref, watch } from "vue";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { deleteTheme } from "@/api/service/theme/theme";
import { resp } from "@/utils/form";
import { Modal } from "@arco-design/web-vue";
import { themForm, showForm, showBoard } from "../data/form";
import { query } from "../data/table";
import { componentList } from "../board/data/data";

const tc = translate("公共模块");
const visible = defineModel("visible");

const current = ref<LcdTheme>();
const props = defineProps<{
  data: LcdGroup;
}>();

const drawItem = () => {
  if (current.value) {
    themForm.value = current.value;
    showBoard.value = true;
    if (current.value.image) {
      componentList.value = current.value.image;
    }
  }
};
const editItem = () => {
  if (current.value) {
    themForm.value = current.value;
    showForm.value = true;
  }
};
const del = () => {
  Modal.confirm({
    content: tc.value["是否执行操作"],
    onOk() {
      if (current.value) {
        resp(deleteTheme, [current.value.themeId]);
      }
    }
  });
};
const selectItem = (item: LcdTheme) => {
  current.value = item;
};

watch(
  visible,
  (v) => {
    if (!v) current.value = undefined;
    else {
      // eslint-disable-next-line prefer-destructuring
      current.value = props.data.items[0];
    }
  },
  {
    immediate: true
  }
);
</script>

<style lang="scss" scoped>
.modal {
  width: 100%;
  height: 100vh;
  background: #8f8f8f9f;
  z-index: 100;
  position: fixed;
  left: 0;
  top: 0;
  .inner {
    width: 60vw;
    min-width: 600px;
    height: 800px;
    .image {
      width: 100%;
      outline: 6px solid rgb(197, 197, 197);
    }
    .list {
      overflow: auto;
      height: calc(100% - 40px);
    }
    li {
      border: 1px solid transparent;
      cursor: pointer;
    }
  }
}
.active {
  border: 1px solid var(--primary) !important;
}
</style>
