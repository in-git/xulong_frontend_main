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
        <div class="justify-between flex">
          <div class="text-999 text-12">{{ t["抖动"] }}</div>
          <a-radio-group @change="setImageisDithered" v-model="isDithered">
            <a-radio :value="false">
              <span class="text-12 text-999">{{ t["原图"] }}</span>
            </a-radio>
            <a-radio :value="true">
              <span class="text-12 text-999">{{ t["抖动"] }}</span>
            </a-radio>
          </a-radio-group>
        </div>
        <!-- <div class="justify-between flex align-center">
          <span class="text-999">{{ t["旋转"] }}</span>
          <a-switch
            v-model="isRotate"
            @change="setRotate"
            size="small"
          ></a-switch>
        </div> -->
        <div class="justify-between flex align-center">
          <div class="text-999 text-12">{{ t["删除图片"] }}</div>
          <a-button shape="circle" size="mini" @click="deleteImage">
            <icon-delete />
          </a-button>
        </div>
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
const isDithered = ref(false);
const src = ref();
const t = translate("模板模块");
const isRotate = ref(false);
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
  if (isDithered.value) {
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
  console.log(isDithered.value);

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
/**
 * todo: 设置旋转
 *
 * */
const setRotate = () => {
  currentShape.value.rotate = !isRotate.value ? 0 : 90;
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
