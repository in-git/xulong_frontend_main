<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-list-item>
        <!-- 编辑区域 -->
        <textarea
          class="textarea mt-2"
          v-model="currentShape.text"
        ></textarea>
      </x-list-item>
      <x-dropdown
        class="px-2"
        :list="colorList"
        @onChange="onChange"
        title="背景颜色"
        v-model:value="currentShape.backgroundColor"
      ></x-dropdown>
      <x-dropdown
        @onChange="onChange"
        class="px-2"
        :list="colorList"
        title="字体颜色"
        v-model:value="currentShape.fontColor"
      ></x-dropdown>
      <x-list-item>
        <x-checkbox @onChange="onChange" title="超出隐藏" v-model:value="currentShape.overflow"></x-checkbox>
        <x-checkbox @onChange="onChange" title="超出换行" v-model:value="currentShape.wrap"></x-checkbox>
        <x-checkbox @onChange="onChange" title="加粗" v-model:value="currentShape.bold"></x-checkbox>
      </x-list-item>
      <x-list-item class="px-2 text-right">
        <x-button text>
          高级配置
          <x-icon name="arrow-right" color="var(--primary)"></x-icon>
        </x-button>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { colorList } from "@/store/static/selection";
import { currentShape } from "@/store/static/shapes";
import { unredo } from "@/store/undo.redo";
import { nextTick, onMounted, ref } from "vue";

function onChange() {
  unredo.save();
}
</script>

<style lang="scss" scoped>
.textarea {
  outline: none;
  height: 100px;
  border: 1px solid #eee;
  border-radius: $radius-small;
  padding: 4px 8px;
  font-size: 12px;
  line-height: 16px;
  color: #999;
  resize: none;
  width: 100%;
  overflow-y: scroll;
}
</style>