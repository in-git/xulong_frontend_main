<template>
  <div class="template-container">
    <TableVue></TableVue>
    <a-modal
      v-model:visible="showForm"
      popup-container=".draw"
      title="Edit"
      width="500px"
      :footer="false"
      :mask-closable="false"
    >
      <FormVue></FormVue>
    </a-modal>
    <Board />
  </div>
</template>

<script setup lang="ts">
import { onUnmounted } from "vue";
import Board from "./board/Board.vue";
import { componentList } from "./board/data/data";
import { showBoard, showForm } from "./data/form";
import FormVue from "./form/Form.vue";
import TableVue from "./table/table.vue";

onUnmounted(() => {
  showBoard.value = false;
  componentList.value = [];
});
</script>

<style lang="scss" scoped></style>
