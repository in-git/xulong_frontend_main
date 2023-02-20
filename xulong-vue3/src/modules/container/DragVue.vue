<template>
  <div class="drag-parent relative w-100 h-100">
    <DynoItem :parent="true" :w="w" :h="h" :scale="stageConfig.scale">
      一些属性
    </DynoItem>
  </div>
</template>

<script setup lang="ts">
import {  ref } from "vue";
import { DynoItem } from "dyno-item";
import "dyno-item/dist/dyno-item.common.css";
import { stageConfig } from "@/store/stage";

const w = ref(50);
const h = ref(50);
</script>
<script lang="ts">
/**
 * todo:
 *
 * */
export default {
  components: {
    DynoItem,
  },
};
</script>
<style></style>
