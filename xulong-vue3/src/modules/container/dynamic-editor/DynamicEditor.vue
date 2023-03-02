<template>
  <div class="dynamic-editor">
    <input placeholder="输入文字" class=""/>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/store/static/shapes";
import { onMounted } from "vue";

onMounted(() => {
  var el = document.getElementById(currentShape.value.id) as HTMLElement;
});
</script>

<style lang="scss" scoped>
.dynamic-editor {
  position: absolute;
}
</style>
