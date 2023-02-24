<template>
  <div class="px-4" v-show="currentShape.id">
    <x-list-item :disabled="!dragBoxConfig.show" hasBorder>
      <x-icon
        :name="item.icon"
        v-for="item in alignList"
        @click="item.event()"
        :title="item.desc"
        class="cursor-pointer"
        :key="item.icon"
      ></x-icon>
    </x-list-item>
    <x-collapse title="基本配置" expand>
      <PositionInfo />
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import PositionInfo from "./sub-components/PositionInfo.vue";
import { findShapeById } from "@/store/events/shape.actions";
import { currentShape, dragBoxConfig, selectSet } from "@/store/static/shapes";
import { ref } from "vue";
import { stageConfig } from "@/store/static/stage";
const alignList = ref([
  {
    icon: "align-top",
    desc: "顶部对齐",
    event() {
      var selectItems = Array.from(selectSet.value);
      selectItems.forEach((id) => {
        var current = findShapeById(id);
        if (!current) return;
        current.y = dragBoxConfig.value.top / stageConfig.value.scale;
      });
    },
  },
  {
    icon: "align-bottom",
    desc: "底部对齐",
    event() {
      var selectItems = Array.from(selectSet.value);
      selectItems.forEach((id) => {
        var current = findShapeById(id);
        if (!current) return;
        current.y =
          dragBoxConfig.value.top / stageConfig.value.scale +
          dragBoxConfig.value.height / stageConfig.value.scale -
          current.h;
      });
    },
  },
  {
    icon: "align-start",
    desc: "左对齐",
    event() {
      var selectItems = Array.from(selectSet.value);
      selectItems.forEach((id) => {
        var current = findShapeById(id);
        if (!current) return;
        current.x = dragBoxConfig.value.left / stageConfig.value.scale;
      });
    },
  },
  {
    icon: "align-end",
    desc: "左对齐",
    event() {
      var selectItems = Array.from(selectSet.value);
      selectItems.forEach((id) => {
        var current = findShapeById(id);
        if (!current) return;
        current.x =
          dragBoxConfig.value.left / stageConfig.value.scale +
          dragBoxConfig.value.width / stageConfig.value.scale -
          current.w;
      });
    },
  },
  {
    icon: "align-center",
    desc: "水平居中",
    event() {
      var selectItems = Array.from(selectSet.value);
      selectItems.forEach((id) => {
        var current = findShapeById(id);
        if (!current) return;
        current.x =
          dragBoxConfig.value.left / stageConfig.value.scale +
          (dragBoxConfig.value.width / stageConfig.value.scale - current.w) / 2;
      });
    },
  },
  {
    icon: "align-middle",
    desc: "垂直居中",
    event() {
      var selectItems = Array.from(selectSet.value);
      selectItems.forEach((id) => {
        var current = findShapeById(id);
        if (!current) return;
        current.y =
          dragBoxConfig.value.top / stageConfig.value.scale +
          (dragBoxConfig.value.height / stageConfig.value.scale - current.h) /
            2;
      });
    },
  },
]);
</script>

<style lang="scss" scoped></style>
