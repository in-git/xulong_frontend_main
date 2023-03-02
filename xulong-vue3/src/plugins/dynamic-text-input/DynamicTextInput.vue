<template>
  <x-drag
    class="dynamic-text-input"
    title="动态文字编辑"
    v-if="showTexteditor"
    @onClose="showTexteditor = false"
  >
    <div class="p-2 flex flex-col gr-3" v-if="currentShape.type === 'd-text'">
      <x-list-item class="justify-between flex">
        <div>字段前的文字</div>
        <input
          type="text"
          placeholder="输入文字"
          v-model.lazy="currentShape.prefix"
        />
      </x-list-item>
      <x-list-item class="justify-between flex">
        <div>当前字段</div>
        <input
          type="text"
          :disabled="true"
          placeholder="输入文字"
          v-model.lazy="currentShape.keyword"
        />
      </x-list-item>
      <x-list-item class="justify-between flex">
        <div>字段后的文字</div>
        <input
          type="text"
          placeholder="输入文字"
          v-model="currentShape.suffix"
        />
      </x-list-item>
      <hr />
      <x-button primary block large @click="showTexteditor = false">确定</x-button>
    </div>
    <div v-else class="no-content flex flex-s">仅对动态文本生效</div>
  </x-drag>
</template>

<script setup lang="ts">
import { currentShape } from "@/store/static/shapes";
import { computed, onMounted, ref, watch } from "vue";
import { showTexteditor } from "./dynamic-text.config";
</script>

<style lang="scss" scoped>
.dynamic-text-input {
  position: fixed;
  border: 1px solid #000;
  background-color: black;
  color: white;
  width: 300px;
  height: fit-content;
  left: 50%;
  top: 50%;
  transform: translatex(-50%) translateY(-50%);
  .no-content {
    height: 200px;
    background-color: white;
    color: #999;
    font-size: 16px;
  }
  input {
    background-color: white;
    line-height: $item-height;
    border-radius: $radius-small;
  }
  input:disabled {
    background-color: gray;
    cursor: not-allowed;
  }
}
</style>
