<template>
  <div>
    <x-collapse expand title="专有配置">
      <div class="px-16">
        <x-list-item>
          <textarea
            @keydown.enter="setSrc"
            v-model="src"
            placeholder="输入图片地址,按enter确认"
            class="p-2"
            v-noPaste
          ></textarea>
        </x-list-item>
        <x-list-item class="justify-between flex align-center">
          <x-checkbox
            @onChange="showSource"
            title="原图"
            v-model:value="source"
          ></x-checkbox>

          <div v-if="!source">
            <label class="inline-flex justify-between mr-4">
              <span class="text-12 mr-1">抖动</span>
              <input
                type="checkbox"
                @change="setImageisDithered"
                name="image"
                :value="isDithered"
              />
            </label>
            <!-- <label class="inline-flex justify-between">
            <span class="text-12 mr-1">黑白</span>
            <input
              type="radio"
              @change="setImageisDithered"
              name="image"
              :value="isDithered"
            />
          </label> -->
          </div>
        </x-list-item>
      </div>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { dithered } from "@/api/service/utils";
import { currentShape } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { ref } from "vue";
const source = ref();
const isDithered = ref();
const src = ref();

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
