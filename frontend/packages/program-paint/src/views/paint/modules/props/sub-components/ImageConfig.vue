<template>
  <div>
    <x-collapse expand :title="t['私有配置']">
      <div>
        <a-textarea
          :autoSize="false"
          allowClear
          @keydown.enter="setSrc"
          v-model="src"
        ></a-textarea>
        <div class="justify-between flex align-center">
          <x-checkbox
            @onChange="showSource"
            title="原图"
            v-model:value="source"
          ></x-checkbox>
          <!-- <a-checkbox
            @change="showSource"
            v-model="source"
          >原图</a-checkbox> -->

          <div v-if="!source">
            <label class="inline-flex justify-between mr-4">
              <span class="text-12 mr-1">{{t['抖动']}}</span>
              <input
                type="checkbox"
                @change="setImageisDithered"
                name="image"
                :value="isDithered"
              />
            </label>
          </div>
        </div>
      </div>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { dithered } from "@/api/service/utils";
import { currentShape } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import translate from '@/hook/useTranslate';
import { ref } from "vue";
const source = ref();
const isDithered = ref();
const src = ref();
const t = translate("模板模块")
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
 * todo: 是否显示原图
 *
 * */
const showSource = () => {
  if (source.value) {
    currentShape.value.cacheSrc = currentShape.value.src;
  }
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
