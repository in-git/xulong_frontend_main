<template>
  <div class="text-advance" v-draggable="true" v-if="textPlugin">
    <div class="flex flex-col h-100">
      <x-drag-header
        title="字体高级配置"
        icon="fonts"
        @onClose="textPlugin = false"
      ></x-drag-header>
      <!-- 当前是字体组件 -->
      <div
        class="type-content flex-1 h-100 p-2"
        v-if="currentShape.type == 'text'"
      >
        <!-- <x-tab :data="tabList"></x-tab> -->

        <div class="tab-content">
          <!-- 基础配置 -->
          <TextBaseConfig />
          <TextServiceConfig />
        </div>
      </div>
      <!-- 当前不是字体组件 -->
      <div class="no-content flex-1 flex-s" v-else>仅对字体组件有效</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/store/static/shapes";
import { unredo } from "@/store/undo.redo";
import { ref } from "vue";
import { textPlugin } from ".";
import TextBaseConfig from "./text-advance/TextBaseConfig.vue";
import TextServiceConfig from "./text-advance/TextServiceConfig.vue";

function onChange() {
  unredo.save();
}
/**
 * todo:
 *
 * */
const onClose = () => {};
</script>

<style lang="scss" scoped>
.text-advance {
  position: fixed;
  background-color: #333;
  width: 300px;
  top: calc(40% - 300px);
  right: 15%;
  border-radius: $radius-small;
  z-index: 40;
  font-size: 12px;
  box-shadow: 0 0 25px #80808065;
  height: 600px;

  .no-content {
    min-height: 200px;
    background-color: #eee;
  }

  .type-content {
    background-color: #f8f8f8;
    min-height: 200px;
    .tab-content {
      height: calc(100% - 30px);
      overflow-y: auto;
    }
  }

  .header {
    border-bottom: 1px solid #999;
    color: white;
  }
}
</style>
