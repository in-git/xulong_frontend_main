<template>
  <div>
    <!-- 对画布的配置 -->
    <x-collapse expand title="画布配置" class="px-4">
      <x-list-item>
        <x-number-input title="宽" :disabled="!stageConfig.customSize" @onChange="changeWidth" :value="w"></x-number-input>
        <x-number-input title="高" v-model:value="stageConfig.h" :disabled="!stageConfig.customSize"></x-number-input>
        <x-checkbox title="自定义" v-tooltip.top="'使用自定义属性将无法预览'" v-model:value="stageConfig.customSize"></x-checkbox>
      </x-list-item>

      <x-dropdown title="背景颜色" :list="colorList" class="px-2" v-model:value="stageConfig.backgroundColor"></x-dropdown>

      <x-list-item class="px-2">
        <x-icon  @click="setPerfectScale" name="aspect-ratio" pointer v-tooltip.top="'尺寸自动适应'"></x-icon>
        <x-icon  @click="stageConfig.scale=1" name="bounding-box-circles" pointer v-tooltip.top="'原比例'"></x-icon>
        <x-icon  @click="setChildCenter" name="geo-alt" pointer v-tooltip.top="'画布位置还原'"></x-icon>
      </x-list-item>
    </x-collapse>

    <x-collapse title="辅助功能配置" class="px-4">
      <x-list-item>
        <!-- 是否显示标尺 -->
        <x-checkbox title="标尺" v-model:value="stageConfig.showRule"></x-checkbox>
        <!-- 显示宽度信息 -->
        <x-checkbox title="宽度" v-model:value="stageConfig.showSize"></x-checkbox>
        <!-- 显示坐标信息 -->
        <x-checkbox title="辅助线" v-model:value="stageConfig.showSubline"></x-checkbox>
        <!-- 镂空手柄 -->
        <x-checkbox title="镂空手柄" v-model:value="stageConfig.ghostHandle"></x-checkbox>
      </x-list-item>
    </x-collapse>

    <x-collapse title="硬件配置" class="px-4">
      <div class="px-2">
        <x-dropdown title="设备颜色" :list="deviceColorList" v-model:value="stageConfig.deviceColor"></x-dropdown>
      </div>
      <x-list-item>
        <!-- 选择尺寸 -->
        <div class="px-2">
          <x-dropdown title="场景选择" :list="smartDevice" @onChange="setStage"></x-dropdown>
        </div>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script lang="ts" setup>
import { setChildCenter, setGhostHandle, setPerfectScale, setStageSize, stageConfig } from "@/store/static/stage";
import { colorList, deviceColorList, smartDevice } from "@/store/static/selection";
import { computed, onMounted, ref, watch } from "vue";

var w = ref(0);
onMounted(() => {
  w.value = stageConfig.value.w;
});
/* 对输入的宽度进行校验 */
const changeWidth = (value: number) => {
  if (value <= 100 || value > 1500) {
    return;
  }
  stageConfig.value.w = value;
};
function setStage(item: any, index: number) {
  var { w, h, scale } = smartDevice.value[index]
  setStageSize(w, h, scale)
}
/**
 * todo: watch属性
 *
 * */

watch(stageConfig.value, () => {
  setGhostHandle(stageConfig.value.ghostHandle);
});
</script>

<style lang="scss" scoped></style>
