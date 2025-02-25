<template>
  <div v-if="visible" class="modal flex justify-center items-center">
    <a-card class="inner" :body-style="{ height: '100%' }">
      <template #title>
        {{ data.name }}
      </template>
      <template #extra>
        <a-button @click="visible = false">
          <IconClose />
        </a-button>
      </template>
      <div class="flex list gap-2 h-full">
        <div>
          <ul class="flex gap-4 flex-col overflow-auto h-full">
            <li v-for="item in data.items" :key="item.themeId" class="relative w-[120px]"
              :class="{ active: current?.themeId === item.themeId }" @click="selectItem(item)">
              <a-card>
                <template #cover>
                  <img :src="item.imgSrc" class="w-full" />
                </template>
                <div>
                  {{ item.themeName }}
                </div>
              </a-card>
            </li>
          </ul>
        </div>
        <div class="flex-1 flex justify-center items-center bg-gray-50 p-3 relative">
          <a-button-group v-if="query.scope === ENUM_DATA_SCOPE.THIS_SHOP" class="absolute bottom-4 right-4 flex gap-8">
            <a-button @click="changeSkin"> 换肤 </a-button>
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
    <FileSelector type="0" @change="save" v-model:visible="showFileSelector" />
  </div>
</template>

<script setup lang="ts">
import { LcdGroup, LcdTheme } from "@/api/service/theme/types";

import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { deleteTheme, selectSkin } from "@/api/service/theme/theme";
import { resp } from "@/utils/form";
import { Modal } from "@arco-design/web-vue";
import { themForm, showForm, showBoard } from "../data/form";
import { query } from "../data/table";
import { componentList } from "../board/data/data";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import { Library } from "@/api/service/library/types";


const showFileSelector = ref(false)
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

const changeSkin = () => {
  showFileSelector.value = true
  // if (current.value) resp(selectSkin, current.value.themeId, current.value.background);
};

const save = (item: Library[]) => {
  if (current.value) resp(selectSkin, current.value.themeId, item[0].uri);
}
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
    },
    okText: tc.value["确定"],
    cancelText: tc.value["取消"]
  });
};
const selectItem = (item: LcdTheme) => {
  current.value = item;
  console.log(item);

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
