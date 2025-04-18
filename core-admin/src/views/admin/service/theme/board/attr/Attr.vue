<template>
  <div class="attr">
    <div v-if="currentComponent">
      <a-card title="画布配置" class="mb-2">
        <a-form layout="vertical" :model="{}">
          <a-form-item label="主题名称">
            <a-input v-model="themForm.themeName" allow-clear> </a-input>
          </a-form-item>
          <a-form-item label="选择背景">
            <a-link class="text-nowrap" @click="visible = true"> {{ tc["背景"] }} </a-link>
          </a-form-item>
        </a-form>
      </a-card>
      <a-card :title="t['基本属性']">
        <div>
          <div class="flex g-4">
            <a-input-number v-model="currentComponent.x">
              <template #prepend> X</template>
            </a-input-number>
            <a-input-number v-model="currentComponent.y">
              <template #prepend> Y</template>
            </a-input-number>
          </div>
          <div class="flex g-4 mt-4">
            <a-input-number v-model="currentComponent.w" disabled>
              <template #prepend>W</template>
            </a-input-number>
            <a-input-number v-model="currentComponent.h" disabled>
              <template #prepend> H</template>
            </a-input-number>
          </div>
        </div>
      </a-card>
      <a-card :title="t['基本操作']" class="mt-3">
        <div class="flex gap-2 flex-wrap items-center">
          <a-button status="danger" @click="deleteComponent"> {{ t["删除"] }}</a-button>
          <a-button @click="edit"> {{ t["编辑"] }} </a-button>
          <a-button @click="moveUp"> {{ t["上移一层"] }} </a-button>
          <a-button @click="moveDown"> {{ t["下移一层"] }}</a-button>
        </div>
      </a-card>
    </div>

    <a-card v-else>
      <a-empty />
    </a-card>

    <Layer></Layer>
    <a-card class="mt-2">
      <div class="flex gap-2">
        <a-button size="mini" @click="close">{{ tc["取消"] }}</a-button>
        <a-button size="mini" type="primary" @click="save">{{ tc["保存"] }}</a-button>
      </div>
    </a-card>
    <FileSelector v-model:visible="visible" @change="selectPic"></FileSelector>
  </div>
</template>

<script setup lang="ts">
import router from "@/router";

import { deleteComponent, moveDown, moveUp } from "../data/actions";
import { componentList, currentComponent } from "../data/data";
import Layer from "./layer/Layer.vue";
import { themForm } from "../../data/form";
import { Library } from "@/api/service/library/types";
import { createTheme, updateTheme } from "@/api/service/theme/theme";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";

const emit = defineEmits(["save", "close"]);
const visible = ref(false);
const t = translate("模板模块");
const tc = translate("公共模块");
const selectPic = (item: Library[]) => {
  themForm.value.background = item[0].uri;
};

const close = async () => {
  emit("close");
};

const save = async () => {
  if (themForm.value.category instanceof Array) {
    themForm.value.category = themForm.value.category.join(",");
  }

  const data = {
    ...themForm.value,
    image: componentList.value
  };
  if (!themForm.value.themeId) {
    await createTheme(data);
  } else {
    await updateTheme(data);
  }
  await close();
};
const edit = () => {
  router.push({
    path: "/paint",
    query: {
      id: currentComponent.value?.templateId,
      lcd: "1"
    }
  });
};
</script>

<style lang="scss" scoped>
.attr {
  height: 100%;
  width: 300px;
}
</style>
