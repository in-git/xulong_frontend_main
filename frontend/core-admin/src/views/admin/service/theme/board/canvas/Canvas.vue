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
    <div v-if="!!themForm.width && !!themForm.height" style="height: calc(100% - 42px)">
      <CanvasContainer
        v-model="currentComponent"
        v-model:scale="themForm.scale"
        :data="componentList"
        :width="themForm.width"
        :height="themForm.height"
        :background="themForm.background"
        edit
      ></CanvasContainer>
    </div>

    <FileSelector v-model:visible="visible" @change="selectPic"></FileSelector>
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { createTheme, updateTheme } from "@/api/service/theme/theme";
import { resp } from "@/utils/form";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import { ref } from "vue";
import { list } from "../../data/curd";
import { resetForm, showBoard, themForm } from "../../data/form";
import { componentList, currentComponent } from "../data/data";
import CanvasContainer from "./CanvasContainer.vue";

const visible = ref(false);

const selectPic = (item: Library[]) => {
  themForm.value.background = item[0].uri;
};
const save = async () => {
  const data = {
    ...themForm.value,
    image: componentList.value
  };
  if (!themForm.value.themeId) {
    await resp(createTheme, data);
  } else {
    await resp(updateTheme, data);
  }
  showBoard.value = false;
  await list();
  resetForm();
};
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
</style>
