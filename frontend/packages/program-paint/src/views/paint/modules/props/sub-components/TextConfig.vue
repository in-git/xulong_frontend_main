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
            <span class="text-12 text-666">{{ t["阿拉伯"] }}</span>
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
        <ColorPicker v-model="currentShape.bgcolor"></ColorPicker>
      </a-space>

      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t["字体颜色"] }}</div>
        <ColorPicker v-model="currentShape.textColor"></ColorPicker>
      </a-space>
    </a-space>
    <a-divider></a-divider>
    <x-list-item class="flex flex-wrap justify-between">
      <a-button size="mini" @click="textCheckout">
        {{ t["自动宽高"] }}
      </a-button>
      <a-checkbox v-model="currentShape.overflow">
        <span class="text-12 text-999">{{ t["超出隐藏"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.wordWrap">
        <span class="text-12 text-999">{{ t["单词换行"] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.bold">
        <span class="text-12 text-999">{{ t["加粗"] }}</span>
      </a-checkbox>
      <div>
        <a-checkbox v-model="underline" @change="setUnderline">
          <span class="text-12 text-999">{{ t["下划线"] }}</span>
        </a-checkbox>
      </div>
      <div>
        <a-checkbox v-model="lineThrough" @change="setlineThrough">
          <span class="text-12 text-999">{{ t["删除线"] }}</span>
        </a-checkbox>
      </div>
    </x-list-item>
    <a-divider></a-divider>
    <div>
      <div>
        <div class="text-999 flex justify-between w-100 mb-12 align-center">
          <div>
            <span class="text-nowrap text-12">{{ t["字体大小"] }}</span>
            <a-input-number
              v-model="currentShape.fontSize"
              size="mini"
              :max="100"
              style="width: 100px"
              :min="12"
            >
            </a-input-number>
          </div>

          <div class="flex justify-between" v-if="currentShape.type==='d-text'">
            <div class="text-12 title text-nowrap text-999 mr-8">显示小数</div>
            <a-switch
              size="small"
              v-model="currentShape.decimal.hasDecimal"
            ></a-switch>
          </div>
        </div>
        <DynamicConfig
          v-if="
            currentShape.type === 'd-text' &&
            Number(currentShape.fieldType) === 1
            &&currentShape.decimal.hasDecimal
          "
        ></DynamicConfig>
      </div>
    </div>
  </x-collapse>

  <x-collapse expand title="字体位置">
    <TextPosition v-model:value="currentShape.textPosition" />
  </x-collapse>
</template>

<script setup lang="ts">
import { currentShape } from "@/data/bus/shapes";
import { getTextDomRect } from "@/utils/dom.utils";
import TextPosition from "./TextPosition.vue";
import translate from "@/hook/useTranslate";
import { onMounted } from "vue";
import { getFonts } from "@/api/service/home";
import { ref } from "vue";
import ColorPicker from "../../components/color-picker/ColorPicker.vue";
import DynamicConfig from "./components/DynamicConfig.vue";
import { watch } from "vue";
/**
 * 注释: 打开文本高级配置
 *
 * */
const t = translate("模板模块");

const underline = ref(false);
const lineThrough = ref(false);
function getArabic(number: number): any {
  if (isNaN(number)) {
    return number;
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
  console.log(currentShape.value.decoration);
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

const setUnderline = () => {
  if (currentShape.value.decoration !== "underline") {
    currentShape.value.decoration = "underline";
  } else {
    currentShape.value.decoration = "";
  }
};
const setlineThrough = () => {
  if (currentShape.value.decoration !== "line-through") {
    currentShape.value.decoration = "line-through";
  } else {
    currentShape.value.decoration = "";
  }
};
watch(
  currentShape,
  () => {
    underline.value = currentShape.value.decoration === "underline";
    lineThrough.value = currentShape.value.decoration === "line-through";
  },
  {
    deep: true,
  }
);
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
.arco-divider {
  margin: 12px 0;
}
</style>
