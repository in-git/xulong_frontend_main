<template>
  <div>
    <div id="base">
      <h2 class="px-2 mt-2 mb-2">基础</h2>
      <x-dropdown
        class="px-2"
        :list="decorationList"
        @onChange="onChange"
        title="装饰线"
        v-model:value="currentShape.decoration"
      ></x-dropdown>
      <x-dropdown
        class="px-2"
        :list="verticalAlignList"
        @onChange="onChange"
        title="垂直对齐"
        v-model:value="currentShape.verticalAlign"
      ></x-dropdown>
      <x-dropdown
        class="px-2"
        :list="fontStyleList"
        @onChange="onChange"
        title="倾斜"
        v-model:value="currentShape.fontStyle"
      ></x-dropdown>

      <hr class="mt-4" />

      <div class="pr-2 mt-2">
        <div class="justify-between flex align-top">
          <div>
            <div>
              <x-number-input
                min="12"
                @onChange="onChange"
                title="大小"
                v-model:value="currentShape.fontSize"
              ></x-number-input>
            </div>
            <div>
              <x-color-input
                title="颜色"
                v-model:value="currentShape.fontColor"
              />
            </div>
          </div>

          <div>
            <TextPosition v-model:value="currentShape.textPosition" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import TextPosition from "./TextPosition.vue";
import {
  decorationList,
  fontStyleList,
  verticalAlignList,
} from "@/store/static/selection";
import { currentShape } from "@/store/static/shapes";
import { unredo } from "@/store/undo.redo";

function onChange() {
  unredo.save();
}
</script>

<style lang="scss" scoped></style>
