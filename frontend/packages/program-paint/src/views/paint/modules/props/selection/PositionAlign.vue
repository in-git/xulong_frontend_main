<template>
  <div class="px-16">
    <div class="text-12 text-666">框内对齐</div>
    <x-list-item
      :disabled="!dragBoxConfig.show"
      hasBorder
      class="flex justify-between"
    >
      <template v-for="item in alignList">
        <a-tooltip :content="item.desc">
          <x-icon
            :name="item.icon"
            @click="item.event()"
            class="cursor-pointer"
            :key="item.icon"
          ></x-icon>
        </a-tooltip>
      </template>
    </x-list-item>
  </div>
</template>

<script setup lang="ts">
import { findShapeById } from "@/store/events/shape.actions";
import { ref } from "vue";
import { stageConfig } from "@/data/bus/stage";
import { selectSet, dragBoxConfig } from "@/data/bus/shapes";
const alignList = ref([
  {
    icon: "align-top",
    desc: "顶部对齐",
    event() {
      var selectItems = Array.from(selectSet.value);
      selectItems.forEach((id) => {
        var current = findShapeById(id);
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
