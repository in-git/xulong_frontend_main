<template>
  <div></div>
</template>

<script setup lang="ts">
import XCollapse from "@/components/collapse/index.vue";
import { dragBoxConfig, selectSet } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import translate from "@/hook/useTranslate";
import { findShapeById } from "@/store/events/shape.actions";
import { ref } from "vue";

const t = translate("模板模块");
</script>

<style lang="scss">
.icon-image {
  width: 26px;
  height: 26px;
  display: flex;
  align-items: center;
  justify-content: center;
  &:hover {
    background-color: #eee;
  }
}
</style>
