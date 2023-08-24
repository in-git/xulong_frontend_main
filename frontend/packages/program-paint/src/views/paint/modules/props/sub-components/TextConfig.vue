<template>
  <x-collapse expand :title="t['私有配置']">
    <a-space fill direction="vertical" class="mt-8">
      <!-- 编辑区域 -->
      <div>
        <textarea
          placeholder="在这里输入文字"
          class="textarea"
          v-noPaste
          v-model="currentShape.text"
          v-focus
        >
        </textarea>
        <div v-if="currentShape.type === 'd-text'" class="text-12">
          <a-typography-text type="warning">
            <IconInfoCircle /> {{ t["谨慎修改"] }}
          </a-typography-text>
        </div>

        <div class="flex justify-between format align-center mt-8">
          <div
            class="flex gc-4 text-666 align-center text-12"
            v-if="currentShape.type === 'd-text'"
          >
            <span>{{ t["分隔符"] }}</span>
            <a-checkbox
              size="mini"
              style="width: 64px"
              v-model="currentShape.format"
            ></a-checkbox>
          </div>
          <div class="flex align-center">
            <span class="text-12 text-666">{{ t['阿拉伯'] }}</span>
            <a-checkbox
              @change="toArabic"
              size="mini"
              style="width: 64px"
              v-model="currentShape.arabic"
            ></a-checkbox>
          </div>
        </div>
      </div>
    </a-space>
    <a-divider />
    <a-space fill direction="vertical" size="medium">
      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t["字体"] }}</div>
        <a-select
          v-model="currentShape.fontFamily"
          size="mini"
          :options="fontFamilyList"
          style="width: 140px"
          :field-names="{ label: 'title' }"
          @change="setFontFamily"
        >
        </a-select>
      </a-space>
      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t["背景颜色"] }}</div>
        <!-- <a-select
          v-model="currentShape.bgcolor"
          size="mini"
          :options="colorList"
          style="width: 140px"
          :field-names="{ label: 'title' }"
        >
        </a-select> -->
        <ColorPicker v-model="currentShape.bgcolor"></ColorPicker>
      </a-space>

      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t["字体颜色"] }}</div>
        <!-- <a-select
          v-model="currentShape.textColor"
          size="mini"
          :options="colorList"
          style="width: 140px"
          :field-names="{ label: 'title' }"
        >
        </a-select> -->
        <ColorPicker v-model="currentShape.textColor"></ColorPicker>
      </a-space>
    </a-space>
    <a-divider></a-divider>
    <x-list-item class="flex flex-wrap justify-between">
      <a-checkbox v-model="currentShape.overflow">
        <span class="text-12 text-999">{{ t["超出隐藏"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.wordWrap">
        <span class="text-12 text-999">{{ t["单词换行"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.bold">
        <span class="text-12 text-999">{{ t["加粗"] }}</span>
      </a-checkbox>
    </x-list-item>
    <a-divider></a-divider>

    <div class="flex justify-between mt-1 align-top px-16 text-position">
      <div class="text-12 text-999 flex flex-col">
        <span class="mb-12">{{ t["字体大小"] }}</span>
        <a-input-number
          v-model="currentShape.fontSize"
          style="width: 100px"
          size="mini"
          :max="100"
          :min="12"
        >
        </a-input-number>
      </div>
      <TextPosition v-model:value="currentShape.textPosition" />
    </div>
    <a-divider></a-divider>
    <x-list-item class="px-16 flex justify-between align-center">
      <a-button size="mini" primary @click="openTextConfig">
        {{ t["高级配置"] }}
      </a-button>
      <a-button size="mini" @click="textCheckout">
        {{ t["自动宽高"] }}
      </a-button>
    </x-list-item>
  </x-collapse>
</template>

<script setup lang="ts">
import { textPlugin } from "@/plugins/text-advance";
import { currentShape } from "@/data/bus/shapes";
import { getTextDomRect } from "@/utils/dom.utils";
import TextPosition from "./TextPosition.vue";
import translate from "@/hook/useTranslate";
import { onMounted ,watch} from "vue";
import { getFonts } from "@/api/service/home";
import { ref } from "vue";
import ColorPicker from "../../components/color-picker/ColorPicker.vue";
/**
 * 注释: 打开文本高级配置
 *
 * */
const t = translate("模板模块");

const openTextConfig = () => {
  textPlugin.value = true;
};
function getArabic(number: number):any {
  if(isNaN(number)){
    return number
  }
  const easternArabicNumbers = [
    "٠",
    "١",
    "٢",
    "٣",
    "٤",
    "٥",
    "٦",
    "٧",
    "٨",
    "٩",
  ];
  const numberString = String(number);
  let result = "";

  for (let i = 0; i < numberString.length; i++) {
    const char = numberString[i];
    if (char === ".") {
      result += ".";
    } else {
      const digit = parseInt(char);
      result += easternArabicNumbers[digit];
    }
  }

  return result;
}
const toArabic = () => {
  if (currentShape.value.arabic) {
    const number = getArabic(currentShape.value.text);
    if (isNaN(number)) {
      currentShape.value.text = number;
    }
  }
};
const fontFamilyList = ref<Array<any>>([]);
function textCheckout() {
  var rect = getTextDomRect(currentShape.value as any);
  currentShape.value.w = Math.round(rect.width);
  currentShape.value.h = Math.round(rect.height);
  currentShape.value.lineHeight = rect.height;
}
onMounted(() => {
  getFonts().then((res) => {
    fontFamilyList.value = res.data;
  });
});

/**
 * 注释: 设置字体
 *
 * */
const setFontFamily = (fontFamily: any) => {
  const target = fontFamilyList.value.find((item) => {
    if (item.value === fontFamily) {
      return item;
    }
  });
  const head = document.querySelector("head") as HTMLHeadElement;
  const style = document.createElement("style");
  style.append(
    ` @font-face{
        font-family:'${target.value}';
        src:url('${target.url}');
      }
    `
  );
  head.append(style);
  currentShape.value.fontFamily = target.value;
};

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
textarea {
  width: 100%;
  border: 1px solid #eee;
  padding: 8px;
  resize: vertical;
  outline: none;
}
.format {
  height: 32px;
  line-height: 32px;
}
</style>
