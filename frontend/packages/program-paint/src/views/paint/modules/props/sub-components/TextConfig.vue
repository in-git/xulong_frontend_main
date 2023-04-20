<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-list-item>
        <!-- 编辑区域 -->
        <div class="relative">
          <a-textarea
            placeholder="在这里输入文字"
            class="textarea"
            v-noPaste
            v-model="currentShape.text"
          >
          </a-textarea>
          <div class="warning-text" v-if="currentShape.type === 'd-text'">
            <x-icon name="exclamation-triangle-fill"></x-icon>
            动态字段,谨慎修改这里的内容
          </div>
        </div>
      </x-list-item>
      <x-list-item>
        <a-space class="flex justify-between" fill>
          <div class="text-12 text-999">背景颜色</div>
          <a-select
            v-model="currentShape.bgcolor"
            size="mini"
            :options="colorList"
            style="width: 120px"
            :field-names="{ label: 'title' }"
          >
          </a-select>
        </a-space>

        <a-space class="flex justify-between" fill>
          <div class="text-12 text-999">字体颜色</div>
          <a-select
            v-model="currentShape.textColor"
            size="mini"
            :options="colorList"
            style="width: 120px"
            :field-names="{ label: 'title' }"
          >
          </a-select>
        </a-space>

        <a-space class="flex justify-between" fill>
          <div class="text-12 text-999">字体</div>
          <a-select
            v-model="currentShape.fontFamily"
            size="mini"
            :options="fontFamilyList"
            style="width: 120px"
            :field-names="{ label: 'title' }"
          >
          </a-select>
        </a-space>
        <!-- <x-dropdown
          :list="colorList"
          @onChange="onChange"
          title="背景颜色"
          v-model:value="currentShape.bgcolor"
        ></x-dropdown> -->
        <!-- <x-dropdown
          @onChange="onChange"
          :list="colorList"
          title="字体颜色"
          v-model:value="currentShape.textColor"
        ></x-dropdown> -->
        <!-- <x-dropdown
          @onChange="onChange"
          :list="fontFamilyList"
          title="字体"
          v-model:value="currentShape.fontFamily"
        ></x-dropdown> -->
      </x-list-item>

      <x-list-item class="flex flex-wrap justify-between px-14">
        <a-checkbox v-model="currentShape.overflow">
          <span class="text-12 text-999">超出隐藏</span>
        </a-checkbox>
        <a-checkbox v-model="currentShape.wordWrap">
          <span class="text-12 text-999">单词换行</span>
        </a-checkbox>
        <a-checkbox v-model="currentShape.bold">
          <span class="text-12 text-999">加粗</span>
        </a-checkbox>
      </x-list-item>
      <a-divider><span class="text-999 text-12">字体对齐</span></a-divider>

      <div class="flex justify-between mt-1 align-top px-16 text-position">
        <div class="text-12 text-999 flex flex-col">
          <x-number-input
            min="12"
            @onChange="onChange"
            title="字体大小"
            v-model:value="currentShape.fontSize"
          ></x-number-input>
        </div>
        <TextPosition v-model:value="currentShape.textPosition" />
      </div>
      <x-div bg="#eee" h="1px"></x-div>
      <x-list-item class="px-16 flex justify-between align-center">
        <x-button primary @click="openTextConfig"> 高级配置 </x-button>
        <x-button text @click="textCheckout">
          单行校正
          <x-icon name="fonts" color="var(--pink)"></x-icon>
        </x-button>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { textPlugin } from "@/plugins/text-advance";
import { colorList, fontFamilyList } from "@/data/system/selection";
import { currentShape } from "@/data/bus/shapes";
import { unredo } from "@/store/undo.redo";
import { getTextDomRect } from "@/utils/dom.utils";
import TextPosition from "./TextPosition.vue";
/**
 * todo: 打开文本高级配置
 *
 * */

const openTextConfig = () => {
  textPlugin.value = true;
};
function onChange() {
  unredo.save();
}

function textCheckout() {
  var rect = getTextDomRect(currentShape.value as any);
  currentShape.value.w = Math.round(rect.width);
  currentShape.value.h = Math.round(rect.height);
  currentShape.value.lineHeight = rect.height;
}
</script>

<style lang="scss" scoped>
.position-title {
  line-height: 1.5;
}
.warning-text {
  color: $warning;
  font-size: 12px;
  position: absolute;
  bottom: calc(0% + 10px);
  left: 5px;
}
</style>
