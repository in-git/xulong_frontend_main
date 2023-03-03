<template>
  <div>
    <div id="base">
      <h2 class="px-2 mt-2 mb-2">
        <x-icon name="diamond" size="14px" class="mr-1"></x-icon>基础
      </h2>
      <x-list-item class="px-4">
        <x-dropdown
          :list="decorationList"
          @onChange="onChange"
          title="装饰线"
          v-model:value="currentShape.decoration"
        ></x-dropdown>
        <x-dropdown
          :list="whiteSpaceList"
          @onChange="onChange"
          title="行内换行"
          v-model:value="currentShape.wrap"
        ></x-dropdown>
        <x-dropdown
          :list="verticalAlignList"
          @onChange="onChange"
          title="垂直对齐"
          v-model:value="currentShape.verticalAlign"
        ></x-dropdown>
        <x-dropdown
          :list="fontStyleList"
          @onChange="onChange"
          title="倾斜"
          v-model:value="currentShape.fontStyle"
        ></x-dropdown>
      </x-list-item>

      <hr class="mt-4" />

      <div class="pr-4 pl-2 mt-2">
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
                v-model:value="currentShape.textColor"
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
import { whiteSpaceList } from '@/store/static/selection';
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

<style lang="scss" scoped>

</style>
