<template>
  <div>
    <div id="base">
      <h6 class="px-16 text-14 mt-8 mb-2">
        <x-icon name="diamond" size="14px" class="mr-2"></x-icon>基础
      </h6>
      <x-list-item class="px-16">
        <x-dropdown
          :list="decorationList"
          @onChange="onChange"
          title="装饰线"
          v-model:value="currentShape.decoration"
        ></x-dropdown>
        <x-dropdown
          :list="whiteSpaceList"
          @onChange="onChange"
          title="换行"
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
      <div class="pr-4 pl-4">
        <x-number-input
          min="0"
          @onChange="onChange"
          title="单词间距"
          v-model:value="currentShape.wordSpacing"
        ></x-number-input>
        <div>
          <x-number-input
            min="0"
            @onChange="onChange"
            title="字符间距"
            v-model:value="currentShape.letterSpacing"
          ></x-number-input>
        </div>
        <div class="justify-between flex align-top">
          <x-color-input title="颜色" v-model:value="currentShape.textColor" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { whiteSpaceList } from "@/data/system/selection";
import {
  decorationList,
  fontStyleList,
  verticalAlignList,
} from "@/data/system/selection";
import { currentShape } from "@/data/bus/shapes";
import { unredo } from "@/store/undo.redo";

function onChange() {
  unredo.save();
}
</script>

<style lang="scss" scoped></style>
