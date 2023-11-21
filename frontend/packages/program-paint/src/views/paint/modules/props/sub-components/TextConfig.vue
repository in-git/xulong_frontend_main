<template>
  <x-collapse expand :title="t['私有配置']">
    <a-space fill direction="vertical" class="mt-8">
      <!-- 编辑区域 -->
      <div>
        <textarea
          v-model="currentShape.text"
          v-noPaste
          v-focus
          placeholder="在这里输入文字"
          class="textarea"
        >
        </textarea>
        <div v-if="currentShape.type === 'd-text'" class="text-12">
          <a-typography-text type="warning">
            <IconInfoCircle /> {{ t['谨慎修改'] }}
          </a-typography-text>
        </div>

        <div class="flex justify-between format align-center mt-8">
          <div
            v-if="currentShape.type === 'd-text'"
            class="flex gc-4 text-666 align-center text-12"
          >
            <span>{{ t['分隔符'] }}</span>
            <a-checkbox
              v-model="currentShape.format"
              size="mini"
              style="width: 64px"
            ></a-checkbox>
          </div>
          <div class="flex align-center">
            <span class="text-12 text-666">{{ t['阿拉伯'] }}</span>
            <a-checkbox
              v-model="currentShape.arabic"
              size="mini"
              style="width: 64px"
              @change="toArabic"
            ></a-checkbox>
          </div>
        </div>
      </div>
    </a-space>
    <a-divider />
    <a-space fill direction="vertical" size="medium">
      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t['字体'] }}</div>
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
        <div class="text-12 text-999">{{ t['背景颜色'] }}</div>
        <ColorPicker v-model="currentShape.bgcolor"></ColorPicker>
      </a-space>

      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t['字体颜色'] }}</div>
        <ColorPicker v-model="currentShape.textColor"></ColorPicker>
      </a-space>
    </a-space>
    <a-divider></a-divider>
    <div class="flex flex-wrap justify-between">
      <a-button size="mini" @click="textCheckout">
        {{ t['自动宽高'] }}
      </a-button>
      <a-checkbox v-model="currentShape.overflow">
        <span class="text-12 text-999">{{ t['超出隐藏'] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.wordWrap">
        <span class="text-12 text-999">{{ t['单词换行'] }}</span>
      </a-checkbox>
      <a-checkbox v-model="wrap" @change="setWhiteSpace">
        <span class="text-12 text-999">{{ t['原始格式'] }}</span>
      </a-checkbox>
      <a-checkbox v-model="currentShape.bold">
        <span class="text-12 text-999">{{ t['加粗'] }}</span>
      </a-checkbox>
      <div>
        <a-checkbox v-model="underline" @change="setUnderline">
          <span class="text-12 text-999">{{ t['下划线'] }}</span>
        </a-checkbox>
      </div>
      <div>
        <a-checkbox v-model="lineThrough" @change="setlineThrough">
          <span class="text-12 text-999">{{ t['删除线'] }}</span>
        </a-checkbox>
      </div>
    </div>
    <a-divider></a-divider>
    <div>
      <div>
        <div class="text-999 flex justify-between w-100 mb-12 align-center">
          <div>
            <span class="text-nowrap text-12">{{ t['字体大小'] }}</span>
            <a-input-number
              v-model="currentShape.fontSize"
              size="mini"
              :max="100"
              style="width: 100px"
              :min="12"
            >
            </a-input-number>
          </div>

          <div
            v-if="currentShape.type === 'd-text'"
            class="flex justify-between"
          >
            <div class="text-12 title text-nowrap text-999 mr-8">显示小数</div>
            <a-switch
              v-model="currentShape.decimal.hasDecimal"
              size="small"
            ></a-switch>
          </div>
        </div>
        <DynamicConfig
          v-if="
            currentShape.type === 'd-text' &&
            Number(currentShape.fieldType) === 1 &&
            currentShape.decimal.hasDecimal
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
  import { currentShape } from '@/data/bus/shapes';
  import { getTextDomRect } from '@/utils/dom.utils';
  import translate from '@/hook/useTranslate';
  import { onMounted, ref, watch } from 'vue';
  import { getFonts } from '@/api/service/home';
  import XCollapse from '@/components/collapse/index.vue';
  import ColorPicker from '../../components/color-picker/ColorPicker.vue';
  import DynamicConfig from './components/DynamicConfig.vue';
  import TextPosition from './TextPosition.vue';
  /**
   * 注释: 打开文本高级配置
   *
   * */
  const t = translate('模板模块');

  const underline = ref(false);
  const wrap = ref(false);
  const lineThrough = ref(false);
  function getArabic(number: number): any {
    // eslint-disable-next-line no-restricted-globals
    if (isNaN(number)) {
      return number;
    }
    const easternArabicNumbers = [
      '٠',
      '١',
      '٢',
      '٣',
      '٤',
      '٥',
      '٦',
      '٧',
      '٨',
      '٩',
    ];

    const numberString = String(number);
    let result = '';

    for (let i = 0; i < numberString.length; i += 1) {
      const char = numberString[i];
      if (char === '.') {
        result += '.';
      } else {
        const digit = parseInt(char, 10);
        result += easternArabicNumbers[digit];
      }
    }

    return result;
  }
  const setWhiteSpace = () => {
    console.log(currentShape.value);
    currentShape.value.wrap = wrap.value ? 'pre' : 'normal';
  };
  const toArabic = () => {
    if (currentShape.value.arabic) {
      const number = getArabic(currentShape.value.text);
      // eslint-disable-next-line no-restricted-globals
      if (isNaN(number)) {
        currentShape.value.text = number;
      }
    }
  };
  const fontFamilyList = ref<Array<any>>([]);
  function textCheckout() {
    const rect = getTextDomRect(currentShape.value as any);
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
      return null;
    });
    const head = document.querySelector('head') as HTMLHeadElement;
    const style = document.createElement('style');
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
    if (currentShape.value.decoration !== 'underline') {
      currentShape.value.decoration = 'underline';
    } else {
      currentShape.value.decoration = '';
    }
  };
  const setlineThrough = () => {
    if (currentShape.value.decoration !== 'line-through') {
      currentShape.value.decoration = 'line-through';
    } else {
      currentShape.value.decoration = '';
    }
  };
  watch(
    currentShape,
    () => {
      underline.value = currentShape.value.decoration === 'underline';
      lineThrough.value = currentShape.value.decoration === 'line-through';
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
