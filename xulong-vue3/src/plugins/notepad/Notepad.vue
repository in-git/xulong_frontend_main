<template>
  <div class="plugins-notepad" v-if="notepadConfig.show">
    <!-- 记事本 -->
    <div
      class="notepad flex flex-col"
      v-if="notepadConfig.show"
      v-draggable="true"
    >
      <x-drag-header
        @onClose="notepadConfig.show = false"
        title="便捷记事本"
      ></x-drag-header>

      <pre
        class="flex-1 p-2 notepad-content"
        contenteditable="true"
        v-html="notepadConfig.content"
      ></pre>
    </div>
  </div>
</template>

<script setup lang="ts">
import { notepadConfig } from ".";
</script>
<script lang="ts">
/**
 * todo:
 *
 * */
export default {
  name: "Notepad",
};
</script>

<style lang="scss" scoped>
.plugins-notepad {
  position: fixed;
  background-color: black;
  top: 0;
  left: 0;
}
.notepad {
  position: fixed;
  z-index: 40;
  width: 400px;
  height: 600px;
  box-shadow: $shadow;
  top: 100px;
  right: 20%;
  border-radius: $radius-small;
  background-color: white;

  .notepad-header {
    border-bottom: 1px solid #999;
    background-color: #333;
    color: white;
    border-top-right-radius: $radius-small;
    border-top-left-radius: $radius-small;
  }
  .notepad-content {
    outline: none;
    overflow-y: scroll;
  }
}
</style>
