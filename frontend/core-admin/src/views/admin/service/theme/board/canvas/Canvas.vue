<template>
  <div class="canvas flex-1">
    <div class="toolbar flex justify-between align-center">
      <div class="flex" style="height: 28px">
        <a-input v-model="themForm.themeName" allow-clear>
          <template #prepend> 标题 </template>
        </a-input>
        <a-divider direction="vertical"></a-divider>
        <a-link class="text-nowrap" @click="visible = true"> 选择背景 </a-link>
      </div>
      <div>
        <a-button size="mini" type="primary" @click="save">保存</a-button>
      </div>
    </div>
    <div class="container">
      <div class="parent" :style="style">
        <draggable-resizable-vue
          v-for="item in componentList"
          :key="item.id"
          v-model:x="item.x"
          v-model:y="item.y"
          v-model:h="item.h"
          v-model:w="item.w"
          :class="[{ active: item.id === currentComponent?.id }]"
          parent=".parent"
          :resizable="false"
          @click="selectItem(item)"
        >
          <img :src="item.imageSrc" class="w-100" />
        </draggable-resizable-vue>
      </div>
    </div>
    <FileSelector v-model:visible="visible" @change="selectPic"></FileSelector>
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { createTheme, updateTheme } from "@/api/service/theme/theme";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import { Message } from "@arco-design/web-vue";
import DraggableResizableVue from "draggable-resizable-vue3";
import { computed, CSSProperties, ref } from "vue";
import { themForm } from "../../data/form";
import { componentList, currentComponent } from "../data/data";
import { DragBox } from "../data/types";

const visible = ref(false);

const selectItem = (item: DragBox) => {
  currentComponent.value = item;
};

const selectPic = (item: Library[]) => {
  themForm.value.background = item[0].uri;
};
const save = async () => {
  let data;
  if (!themForm.value.themeId) {
    data = await createTheme({
      ...themForm.value,
      image: componentList.value
    });
    Message.success(data.msg);
  } else {
    data = await updateTheme({
      ...themForm.value,
      image: componentList.value
    });
  }
  Message.success(data.msg);
};
const style = computed((): CSSProperties => {
  return {
    width: `${themForm.value.width}px`,
    height: `${themForm.value.height}px`,
    background: `url(${themForm.value.background})`
  };
});
</script>

<style lang="scss" scoped>
$hh: 42px;
.canvas {
  height: 100%;
  width: 100%;
}
.toolbar {
  height: $hh;
  line-height: $hh;
  padding: 0 8px;
  border: 1px solid #ddd;
  border-bottom: none;
}
.parent {
  border: 1px dashed #ddd;
  height: calc(100% - $hh);
  width: 100%;
}
.container {
  width: 100%;
  height: calc(100% - $hh);
  border: 1px solid #ddd;
  display: flex;
  justify-content: center;
  align-items: center;
  background-size: cover;
  background-position: center;
}
.drv-draggable {
  overflow: hidden;
}
.active {
  border: 1px solid var(--primary) !important;
}
</style>
