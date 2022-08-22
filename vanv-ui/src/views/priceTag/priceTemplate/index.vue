<template>
  <div class="x-container">
    <div class="pictrue">
      <x-pictrue></x-pictrue>
    </div>
    <div class="drawing-board">
      <drawing-board></drawing-board>
    </div>
    <div class="control">
      <x-control></x-control>
    </div>
  </div>
</template>

<script>
import XControl from "./control/x-control.vue";
import drawingBoard from "./drawing-board/drawing-board.vue";
import xPictrue from "./pictrue/x-pictrue.vue";
export default {
  components: {
    xPictrue,
    drawingBoard,
    XControl,
  },
};
</script>

<style lang="scss" scoped>
.x-container {
  padding: var(--content-padding);
  background-color: var(--bgcolor);
  height: calc(100vh - 95px);
  overflow: hidden;
  display: grid;
  grid-template-columns: auto 1fr 300px;
  min-width: 1280px;
  column-gap: 20px;
  .drawing-board {
    background-color: white;
    flex: 1;
    border-radius: var(--border-radius);
  }
  .control {
    background-color: white;
    border-radius: var(--border-radius);
  }
}
</style>
<style>
@import "../../../assets/styles/bootstrap.min.css";
@import "../../../assets/styles/shape.scss";
</style>