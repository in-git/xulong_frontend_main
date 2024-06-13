<template>
  <div class="attr">
    <div v-if="currentComponent">
      <a-card title="基本属性">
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
            <a-input-number v-model="currentComponent.w">
              <template #prepend>W</template>
            </a-input-number>
            <a-input-number v-model="currentComponent.h">
              <template #prepend> H</template>
            </a-input-number>
          </div>
        </div>
      </a-card>
      <a-card title="基本操作" class="mt-12">
        <div class="flex g-8 flex-wrap">
          <a-button status="danger" @click="deleteComponent"> 删除 </a-button>
          <a-button @click="edit"> 编辑 </a-button>
          <a-button @click="moveUp"> 上移 </a-button>
          <a-button @click="moveDown"> 下移 </a-button>
        </div>
      </a-card>
    </div>

    <a-card v-else title="请选择组件">
      <a-empty />
    </a-card>
    <Layer></Layer>
  </div>
</template>

<script setup lang="ts">
import router from "@/router";
import { collide } from "@/utils/utils";
import { deleteComponent } from "../data/curd";
import { componentList, currentComponent } from "../data/data";
import { DragBox } from "../data/types";
import Layer from "./layer/Layer.vue";

const edit = () => {
  router.push({
    path: "/paint",
    query: {
      id: currentComponent.value?.templateId,
      lcd: "1"
    }
  });
};

const getPosition = (item: DragBox) => {
  return {
    x: item.x,
    y: item.y,
    height: item.h,
    width: item.w
  };
};
const moveUp = () => {
  componentList.value = componentList.value.filter((e) => {
    if (!currentComponent.value || e.id === currentComponent.value.id) return e;
    const rect1 = getPosition(e);
    const rect2 = getPosition(currentComponent.value);
    if (collide(rect1, rect2)) {
      const { z } = currentComponent.value;
      if (currentComponent.value.z < e.z) {
        currentComponent.value.z = e.z;
        e.z = z;
      }
    }
    return e;
  });
};

const moveDown = () => {
  componentList.value = componentList.value.filter((e) => {
    if (!currentComponent.value || e.id === currentComponent.value.id) return e;
    const rect1 = getPosition(e);
    const rect2 = getPosition(currentComponent.value);
    if (collide(rect1, rect2)) {
      const { z } = currentComponent.value;
      if (currentComponent.value.z > e.z && currentComponent.value.z > 0) {
        currentComponent.value.z = e.z;
        e.z = z;
      }
    }
    return e;
  });
};
</script>

<style lang="scss" scoped>
.attr {
  width: 300px;
}
</style>
