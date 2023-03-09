<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-list-item class="px-2">
        <!-- 编辑区域 -->
        <div class="relative">
          <textarea
            placeholder="在这里输入文字"
            class="textarea"
            v-noPaste
            v-model="currentShape.text"
          >
          </textarea>
          <div class="warning-text" v-if="currentShape.type === 'd-text'">
            <x-icon name="exclamation-triangle-fill"></x-icon>
            动态字段,谨慎修改这里的内容
          </div>
        </div>
      </x-list-item>
      <x-list-item class="px-2">
        <x-dropdown
          :list="colorList"
          @onChange="onChange"
          title="背景颜色"
          v-model:value="currentShape.bgcolor"
        ></x-dropdown>
        <x-dropdown
          @onChange="onChange"
          :list="colorList"
          title="字体颜色"
          v-model:value="currentShape.textColor"
        ></x-dropdown>
        <x-dropdown
          @onChange="onChange"
          :list="fontFamilyList"
          title="字体"
          v-model:value="currentShape.fontFamily"
        ></x-dropdown>
      </x-list-item>

      <x-list-item class="flex flex-wrap justify-between">
        <x-checkbox
          @onChange="onChange"
          title="超出隐藏"
          v-model:value="currentShape.overflow"
        ></x-checkbox>
        <x-checkbox
          @onChange="onChange"
          title="单词换行"
          v-model:value="currentShape.wordWrap"
        ></x-checkbox>
        <x-checkbox
          @onChange="onChange"
          title="加粗"
          v-model:value="currentShape.bold"
        ></x-checkbox>
      </x-list-item>
      <x-div bg="#eee" h="1px"></x-div>
      <!-- <x-button-group
        title="字体大小"
        class="px-2"
        v-model:active="currentShape.fontSize"
        :data="sizeList"
      ></x-button-group> -->

      <div class="flex justify-between mt-1 align-top px-2 text-position">
        <div class="text-12 text-999 flex flex-col">
          <x-number-input
            min="12"
            @onChange="onChange"
            title="字体大小"
            v-model:value="currentShape.fontSize"
          ></x-number-input>
          <x-number-input
            min="0"
            @onChange="onChange"
            title="字符间距"
            v-model:value="currentShape.letterSpacing"
          ></x-number-input>
          <x-number-input
            min="0"
            @onChange="onChange"
            title="单词间距"
            v-model:value="currentShape.wordSpacing"
          ></x-number-input>
        </div>
        <TextPosition v-model:value="currentShape.textPosition" />
      </div>
      <x-div bg="#eee" h="1px"></x-div>
      <x-list-item class="px-2 flex justify-between align-center">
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
import { computed, onMounted, ref, watch } from "vue";
import TextPosition from "./TextPosition.vue";
/**
 * todo: 打开文本高级配置
 *
 * */

const text = ref();
const openTextConfig = () => {
  textPlugin.value = true;
};
function onChange() {
  unredo.save();
}
const sizeList = ref([
  {
    title: "大",
    value: "20",
  },
  {
    title: "中",
    value: "14",
  },
  {
    title: "小",
    value: "12",
  },
]);

const positionMap = ref([
  {
    title: "左",
    value: "flex-a",
  },
  {
    title: "中",
    value: "flex-s",
  },
  {
    title: "右",
    value: "flex-d",
  },
]);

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
.warning-text {
  color: $warning;
  font-size: 12px;
  position: absolute;
  bottom: calc(0% + 10px);
  left: 5px;
}
</style>
