<template>
  <div>
    <XModal v-model="showBoard">
      <div class="flex h-full flex-col p-2">
        <!-- <BoardHead /> -->
        <div class="canvas-wrapper">
          <TemplateVue @close="close"></TemplateVue>
          <CanvasVue />
          <Attr @close="close" />
        </div>
      </div>
    </XModal>
  </div>
</template>

<script setup lang="ts">
import { showBoard } from "../data/form";
import Attr from "./attr/Attr.vue";
import CanvasVue from "./canvas/Canvas.vue";
import "./data/event";
import TemplateVue from "./template/Template.vue";

const close = () => {
  showBoard.value = false;
};
const t = translate("模板模块");
</script>

<style lang="scss" scoped>
.canvas-wrapper {
  flex: 1;
  overflow-y: hidden;
  @apply flex gap-3 flex-1;
}
</style>
