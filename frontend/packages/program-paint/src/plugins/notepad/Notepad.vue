<template>
  <x-drag
    v-if="notepadConfig.show"
    class="notepad"
    :title="notepadConfig.title"
    @onClose="notepadConfig.show = false"
  >
    <div class="notepad-menu border-bottom">
      <ul class="flex">
        <li
          v-for="(item, key) in menuList"
          :key="key"
          v-clickoutside="closeMenu"
          class="text-12 relative"
          @click="item.showDropdown = true"
        >
          <div class="menu-title">{{ item.title }}</div>
          <ul v-if="item.showDropdown" class="dropdown">
            <li
              v-for="(v, k) in item.children"
              :key="k"
              class="px-16"
              @click="v.event"
            >
              {{ v.title }}
            </li>
          </ul>
        </li>
      </ul>
    </div>
    <!-- 记事本 -->
    <pre
      ref="textContent"
      class="flex-1 p-2 notepad-content"
      contenteditable="true"
      v-html="notepadConfig.content"
    ></pre>
  </x-drag>
</template>

<script setup lang="ts">
  import { downloadText } from '@/utils/utils';
  import { ref } from 'vue';
  import { notepadConfig } from '.';

  const textContent = ref();
  const menuList = ref([
    {
      title: '文件',
      showDropdown: false,
      children: [
        {
          title: '下载',
          event() {
            const dom = textContent.value as HTMLElement;
            downloadText(dom.innerText);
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
    // eslint-disable-next-line no-return-assign
    menuList.value.forEach((e) => (e.showDropdown = false));
  };
</script>

<script lang="ts">
  export default {
    name: 'Notepad',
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
      height: calc(100% - 32px);
      margin: 0;
    }
    .notepad-menu {
      line-height: $item-height;
      .dropdown {
        position: absolute;
        width: 140px;
        left: 0;
        top: calc(100% + 4px);
        background-color: white;
        border: 2px solid #eee;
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
        padding: 0 8px;
        width: 60px;
        text-align: center;
        &:hover {
          background-color: #eee;
          color: $primary;
        }
      }
    }
  }
  pre {
    white-space: pre-wrap;
  }
</style>
