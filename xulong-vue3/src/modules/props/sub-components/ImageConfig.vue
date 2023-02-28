<template>
  <div>
    <x-collapse expand title="专有配置">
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
              type="radio"
              @change="setImageisDithered"
              name="image"
              :value="isDithered"
            />
          </label>
          <label class="inline-flex justify-between">
            <span class="text-12 mr-1">黑白</span>
            <input
              type="radio"
              @change="setImageisDithered"
              name="image"
              :value="isDithered"
            />
          </label>
        </div>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { dithered } from "@/api/service/utils";
import { currentShape } from "@/store/static/shapes";
import { stageConfig } from "@/store/static/stage";
import { ref } from "vue";
const source = ref();
const isDithered = ref();

/**
 * todo: 设置黑白抖动
 *
 * */
const setImageisDithered = async () => {
  if (!isDithered.value) {
    var image = await dithered({
      color: stageConfig.value.deviceColor,
      height: currentShape.value.h,
      width: currentShape.value.w,
      str: currentShape.value.src,
    });
    currentShape.value.cacheSrc=image.data
  } else {
    console.log(21311);
  }
  isDithered.value = !isDithered.value;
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

<style lang="scss" scoped></style>
