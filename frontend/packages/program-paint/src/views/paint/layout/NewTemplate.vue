<template>
  <div v-show="show" class="wrap flex flex-s">
    <div class="inner flex flex-col justify-between">
      <div class="input">
        <input
          ref="input"
          v-model="stageConfig.name"
          type="text"
          :placeholder="t['请输入模板名称']"
        />
      </div>
      <div class="flex-1 flex gc-8">
        <div class="device-color">
          <div class="mb-12">{{ t['价签颜色'] }}</div>
          <ul class="flex gr-8 flex-col">
            <li
              v-for="(item, key) in deviceColorList"
              :key="key"
              :class="{ active: item.value === stageConfig.deviceColor }"
              @click="selectColor(item.value)"
            >
              {{ item.title }}
            </li>
          </ul>
        </div>
        <div class="device-size flex-1">
          <div class="mb-12">
            {{ t['价签尺寸'] }} 【{{ resolutionlist.length }}】
          </div>
          <ul>
            <li
              v-for="(item, key) in resolutionlist"
              :key="key"
              :class="{
                active: stageConfig.resolutionId === item.resolutionId,
              }"
              class="flex flex-s flex-col relative"
              @click="selectResolution(item.resolutionId)"
            >
              <div class="shape" :style="shapeStyle(item)"></div>
              <div class="absolute b-0 l-0 px-12">
                {{ item.description }}
              </div>
            </li>
          </ul>
        </div>
      </div>

      <div class="text-center">
        <div class="comfirm" @click="confirm">{{ t['确定'] }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import {
    propMode,
    setGhostHandle,
    setPerfectScale,
    setStageSize,
    stageConfig,
  } from '@/data/bus/stage';
  import { deviceColorList } from '@/data/system/selection';
  import { resolutionlist } from '@/views/paint/layout/init';
  import { ref, watch, onMounted, CSSProperties } from 'vue';
  import translate from '@/hook/useTranslate';
  import { shapeList } from '@/data/bus/shapes';
  import { IResolution } from '@/api/service/resolution/resolution';

  const t = translate('模板模块');

  const emit = defineEmits(['update:show']);
  watch(stageConfig.value, () => {
    setGhostHandle(stageConfig.value.ghostHandle);
  });

  const input = ref();
  const props = defineProps<{
    show: boolean;
  }>();
  const selectResolution = (id: string) => {
    shapeList.value = [];
    propMode.value = true;
    const res = resolutionlist.value.find((e) => {
      if (e.resolutionId === id) {
        return e;
      }
      return null;
    });
    stageConfig.value.resolutionId = id;
    if (res) {
      const { width, height, scale } = res;
      setStageSize(width, height, Number(scale));
    }
  };
  const shapeStyle = (item: IResolution): CSSProperties => {
    const wRatio = item.width / item.height;
    return {
      height: `${40 / wRatio}px`,
      width: `${40}px`,
    };
  };
  onMounted(() => {
    const inputEl = input.value as HTMLInputElement;
    inputEl.onfocus = () => {
      inputEl.select();
    };
  });
  const selectColor = (color: any) => {
    stageConfig.value.deviceColor = color;
  };

  const confirm = () => {
    emit('update:show', !props.show);
    setPerfectScale();
  };
</script>

<style lang="scss" scoped>
  .wrap {
    width: 100%;
    height: 100%;
    left: 0;
    top: 0;
    position: absolute;
    background-color: #3333336b;
    .inner {
      width: 800px;
      height: 600px;
      gap: 20px;
      padding: 20px;
      background-color: #f5f2f3;
    }
    .input {
      text-align: center;
      input {
        background-color: white;
        border-radius: 24px;
        width: 400px;
        height: 42px;
        text-align: center;
        border: 2px solid transparent;
        &:hover {
          border: 2px solid #000;
        }
      }
    }

    %device {
      background-color: white;
      border-radius: 8px;
      padding: 20px;
    }
    .device-color {
      width: 200px;
      @extend %device;
      li {
        background-color: #f5f2f3;
        line-height: 32px;
      }
    }
    .device-size {
      @extend %device;
      ul {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(96px, 0.25fr));
        gap: 12px;
      }
      li {
        width: 96px;
        height: 96px;
        border: 1px solid #eee;
      }
    }
    div.comfirm {
      background-color: var(--primary);
      display: inline-block;
      width: 200px;
      text-align: center;
      color: white;
      border-radius: 16px;
      line-height: 32px;
      cursor: pointer;
    }
    li.active {
      color: white !important;
      background: linear-gradient(45deg, #74b0ff, #73defe, #74b0ff);
    }
    li {
      text-align: center;
      color: #666;
      cursor: pointer;
      border: 1px solid transparent;
      border-radius: 4px;
      &:hover {
        $color: #73defe;
        border: 1px solid $color;
        color: $color;
      }
    }
    .shape {
      border: 1px solid #666;
      background-color: #f8f8f8;
    }
  }
</style>
