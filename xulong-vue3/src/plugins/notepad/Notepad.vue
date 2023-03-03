<template>
  <x-drag
    class="notepad"
    v-if="notepadConfig.show"
    @onClose="notepadConfig.show = false"
    title="便捷记事本"
  >
    <div class="notepad-menu px-2">
      <ul>
        菜单
      </ul>
    </div>
    <!-- 记事本 -->
    <pre
      class="flex-1 p-2 notepad-content"
      contenteditable="true"
      v-html="notepadConfig.content"
    ></pre>
  </x-drag>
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
    height: 100%;
    margin: 0;
  }
}
</style>
