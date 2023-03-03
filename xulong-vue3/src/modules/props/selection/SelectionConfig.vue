<template>
  <div>
    <x-collapse expand title="对齐">
      <PositionAlign />
      <div class="text-12 text-666">分布</div>
      <x-list-item class="flex px-2">
        <x-icon
          :name="item.icon"
          v-for="item in alignList"
          @click="item.event()"
          v-tooltip.top="item.desc"
          class="cursor-pointer"
          :key="item.icon"
        ></x-icon>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { findShapeById } from "@/store/events/shape.actions";
import { selectSet, dragBoxConfig } from "@/store/static/shapes";
import { stageConfig } from "@/store/static/stage";
import { ref } from "vue";
import PositionAlign from "./PositionAlign.vue";
const alignList = ref([
  {
    icon: "columns-gap",
    desc: "水平平均分布",
    event() {
      var selectItems = Array.from(selectSet.value);

      var dw = Math.floor(dragBoxConfig.value.width / stageConfig.value.scale);
      var dl = dragBoxConfig.value.left / stageConfig.value.scale;

      var totalMax =
        dw -
        selectItems.reduce((acc, id) => {
          return (acc += findShapeById(id).w);
        }, 0);
      var length = selectItems.length;
      for (let index = 0; index < length; index++) {
        var current = findShapeById(selectItems[index]);
        current.x = (dw / length) * index + dl + totalMax / length / 2;
      }
    },
  },
  {
    icon: "columns",
    desc: "垂直平均分布",
    event() {
      var selectItems = Array.from(selectSet.value);

      var dh = Math.floor(dragBoxConfig.value.height / stageConfig.value.scale);
      var dt = dragBoxConfig.value.top / stageConfig.value.scale;

      var totalMax =
        dh -
        selectItems.reduce((acc, id) => {
          return (acc += findShapeById(id).h);
        }, 0);
      var length = selectItems.length;
      for (let index = 0; index < length; index++) {
        var current = findShapeById(selectItems[index]);
        current.y = (dh / length) * index + dt + totalMax / length / 2;
      }
    },
  },
]);
</script>

<style lang="scss" scoped></style>
