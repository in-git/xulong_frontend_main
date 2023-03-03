<template>
  <x-drag
    class="notepad"
    v-if="notepadConfig.show"
    @onClose="notepadConfig.show = false"
    title="便捷记事本"
  >
    <div class="notepad-menu border-bottom">
      <ul class="flex">
        <li
          class="text-12 relative"
          v-for="item in menuList"
          @click="item.showDropdown = true"
          v-clickoutside="closeMenu"
        >
          <div class="menu-title">{{ item.title }}</div>
          <ul class="dropdown" v-if="item.showDropdown">
            <li v-for="v in item.children" class="px-2" @click="v.event">
              {{ v.title }}
            </li>
          </ul>
        </li>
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
import { downloadText } from "@/utils/utils";
import { ref } from "vue";
import { notepadConfig } from ".";

const menuList = ref([
  {
    title: "文件",
    showDropdown: false,
    children: [
      {
        title: "下载",
        event() {
          console.log("===");

          downloadText(notepadConfig.content);
          closeMenu();
        },
      },
    ],
    event(item: any) {
      item.showDropdown = false;
    },
  },
]);

const closeMenu = () => {
  menuList.value.forEach((e) => (e.showDropdown = false));
};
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
  .notepad-menu {
    line-height: $item-height;
    .dropdown {
      position: absolute;
      width: 140px;
      left: 0;
      top: 100%;
      background-color: white;
      border: 1px solid #eee;
      li {
        &:hover {
          background-color: $primary;
          color: white;
        }
      }
    }
    li {
      cursor: pointer;
    }
    .menu-title {
      letter-spacing: 2px;
      padding: 0 16px;
      &:hover {
        background-color: #eee;
        color: $primary;
      }
    }
  }
}
</style>
