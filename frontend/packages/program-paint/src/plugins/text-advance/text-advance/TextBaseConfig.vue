<template>
  <div>
    <div id="base">
      <h6 class="px-16 text-14 mt-8 mb-2"><IconStorage class="mr-4" />{{t['基础配置']}}</h6>
      <a-space direction="vertical" fill size="small" class="px-16 mt-16">
        <a-row>
          <a-col :span="12">
            <span class="text-999 text-12">{{ t['装饰线'] }}</span>
          </a-col>
          <a-col :span="12">
            <a-select
              v-model="currentShape.decoration"
              size="mini"
              :options="decorationList"
              :field-names="{ label: 'title' }"
              @change="onChange"
            >
            </a-select>
          </a-col>
        </a-row>
        <a-row>
          <a-col :span="12">
            <span class="text-999 text-12">{{ t['换行'] }}</span>
          </a-col>
          <a-col :span="12">
            <a-select
              v-model="currentShape.wrap"
              size="mini"
              :options="whiteSpaceList"
              :field-names="{ label: 'title' }"
              @change="onChange"
            >
            </a-select>
          </a-col>
        </a-row>
        <a-row>
          <a-col :span="12">
            <span class="text-999 text-12">{{ t['倾斜'] }}</span>
          </a-col>
          <a-col :span="12">
            <a-select
              v-model="currentShape.fontStyle"
              size="mini"
              :options="fontStyleList"
              :field-names="{ label: 'title' }"
              @change="onChange"
            >
            </a-select>
          </a-col>
        </a-row>
        <a-row>
          <a-col :span="12">
            <span class="text-999 text-12">{{ t['单词间距'] }}</span>
          </a-col>
          <a-col :span="12">
            <a-input-number
              v-model="currentShape.wordSpacing"
              @change="onChange"
              size="mini"
            ></a-input-number>
          </a-col>
        </a-row>
        <a-row>
          <a-col :span="12">
            <span class="text-999 text-12">{{ t['字符间距'] }}</span>
          </a-col>
          <a-col :span="12">
            <a-input-number
              v-model="currentShape.letterSpacing"
              @change="onChange"
              size="mini"
            ></a-input-number>
          </a-col>
        </a-row>
        <a-row>
          <a-col :span="12">
            <span class="text-999 text-12">{{ t["字体颜色"] }}</span>
          </a-col>
          <a-col :span="12">
            <x-color-input v-model:value="currentShape.textColor" />
          </a-col>
        </a-row>
      </a-space>
    </div>
  </div>
</template>

<script setup lang="ts">
import { whiteSpaceList } from "@/data/system/selection";
import { decorationList, fontStyleList } from "@/data/system/selection";
import { currentShape } from "@/data/bus/shapes";
import { unredo } from "@/store/undo.redo";
import translate from "@/hook/useTranslate";
const t = translate("模板模块");
function onChange() {
  unredo.save();
}
</script>

<style lang="scss" scoped></style>
