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
        <div class="flex gc-8">
          <a-button status="danger" @click="deleteComponent"> 删除 </a-button>
          <a-button @click="edit"> 编辑 </a-button>
        </div>
      </a-card>
    </div>

    <a-card v-else title="请选择组件">
      <a-empty />
    </a-card>
  </div>
</template>

<script setup lang="ts">
import router from "@/router";
import { deleteComponent } from "../data/curd";
import { currentComponent } from "../data/data";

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
  width: 300px;
}
</style>
