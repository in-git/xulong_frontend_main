<template>
  <div>
    <a-modal
      v-model:visible="showBoard"
      :body-style="{ height: '100%' }"
      :footer="false"
      fullscreen
      unmount-on-close
      title="画板"
    >
      <div class="flex gc-12 h-100">
        <TemplateVue></TemplateVue>
        <CanvasVue />
        <Attr />
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { showBoard } from "../data/form";
import Attr from "./attr/Attr.vue";
import CanvasVue from "./canvas/Canvas.vue";
import TemplateVue from "./template/Template.vue";
</script>

<style lang="scss" scoped></style>
