<template>
  <div>
    <x-collapse expand :title="t['私有配置']">
      <a-space direction="vertical" fill>
        <a-textarea
          :autoSize="false"
          allowClear
          @keydown.enter="setSrc"
          v-model="src"
          placeholder="Image Src"
          class="w-100"
        ></a-textarea>
        <div class="justify-between flex-col flex">
          <div>{{ t["抖动"] }}</div>
          <a-radio-group @change="setImageisDithered">
            <a-radio value="A">
              <span class="text-12 text-999">{{ t["原图"] }}</span>
            </a-radio>
            <a-radio value="B">
              <span class="text-12 text-999">{{ t["抖动"] }}</span>
            </a-radio>
          </a-radio-group>
        </div>
        <a-space fill direction="vertical">
          <span>{{ t["旋转"] }}</span>
          <a-slider
            :default-value="0"
            v-model="currentShape.rotate"
            :max="360"
            :step="180"
          />
        </a-space>
        <a-space>
          <a-button shape="circle" size="mini" @click="deleteImage">
            <icon-delete />
          </a-button>
        </a-space>
      </a-space>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { dithered } from "@/api/service/utils";
import { currentShape } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import translate from "@/hook/useTranslate";
import { ref } from "vue";
const source = ref();
const isDithered = ref();
const src = ref();
const t = translate("模板模块");
/**
 * todo: 确定
 *
 * */
const setSrc = () => {
  currentShape.value.src = src.value;
  currentShape.value.cacheSrc = src.value;
};
/**
 * todo: 设置黑白抖动
 *
 * */
const setImageisDithered = async () => {
  if (!isDithered.value && !!currentShape.value.cacheSrc) {
    var image = await dithered({
      color: stageConfig.value.deviceColor,
      height: currentShape.value.h,
      width: currentShape.value.w,
      str: currentShape.value.src,
    });
    currentShape.value.cacheSrc = image.data;
  } else {
    currentShape.value.cacheSrc = currentShape.value.src;
  }
  isDithered.value = !isDithered.value;
  currentShape.value.keep = isDithered.value;
};
/**
 * todo:
 *
 * */
const deleteImage = () => {
  currentShape.value.cacheSrc = "";
  currentShape.value.rotate = 0;
};
</script>

<style lang="scss" scoped>
textarea {
  width: 100%;
  resize: none;
  height: 100px;
  border: 1px solid #eee;
  border-radius: $radius-small;
}
</style>
