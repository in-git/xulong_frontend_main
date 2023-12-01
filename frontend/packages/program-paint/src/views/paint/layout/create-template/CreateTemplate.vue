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
        <div class="sidebar">
          <div class="mb-12">{{ t['价签颜色'] }}</div>
          <ul class="flex gr-8 flex-col device-color">
            <li
              v-for="(item, key) in deviceColorList"
              :key="key"
              :class="{ active: item.value === stageConfig.deviceColor }"
              @click="selectColor(item.value)"
            >
              {{ item.title }}
            </li>
          </ul>
          <a-divider></a-divider>
          <div class="mb-12">方向</div>
          <ul class="flex w-100 flex-wrap direction">
            <li
              v-for="item in directions"
              :key="item.direction"
              class="p-8 w-45"
              :class="{ active: item.direction === stageConfig.split }"
              @click="selectDirection(item)"
            >
              <img :src="item.image" width="64" />
            </li>
          </ul>
        </div>
        <div class="device-size flex-1">
          <div class="mb-12">
            {{ t['价签尺寸'] }} 【{{ resolutionlist.length }}】
          </div>
          <ul class="flex">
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
  import { ref, watch, onMounted, CSSProperties, h } from 'vue';
  import translate from '@/hook/useTranslate';
  import { shapeList } from '@/data/bus/shapes';
  import { IResolution } from '@/api/service/resolution/resolution';
  import { IDirection, splitScreen, directions } from './create-template';

  const t = translate('模板模块');

  const emit = defineEmits(['update:show']);
  watch(stageConfig.value, () => {
    setGhostHandle(stageConfig.value.ghostHandle);
  });
  const selectDirection = (item: IDirection) => {
    stageConfig.value.split = item.direction;
  };
  const input = ref();
  const props = defineProps<{
    show: boolean;
  }>();

  const selectResolution = (id: string) => {
    shapeList.value = [];
    propMode.value = true;

    stageConfig.value.resolutionId = id;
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
    const res = resolutionlist.value.find((e) => {
      if (e.resolutionId === stageConfig.value.resolutionId) {
        return e;
      }
      return null;
    });
    // resetStage();
    stageConfig.value.subs = [];
    if (res) {
      const { width, height, scale } = res;
      // setStageSize(width, height, Number(scale));

      setStageSize(width, height, Number(scale));
      splitScreen(width, height);
      setPerfectScale();
    }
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
    z-index: 100;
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
    ul.device-color {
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
        overflow: hidden;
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
      background: #f5f2f3;
      color: black;
      border: 1px solid var(--primary);

      text-shadow: 0 0 2px white;
      .shape {
        background-color: white;
      }
    }
    li {
      text-align: center;
      color: #666;
      cursor: pointer;
      outline: 1px solid transparent;
      border-radius: 4px;
      &:hover {
        $color: var(--primary);
        outline: 1px solid $color;
      }
    }
    .shape {
      background-color: #f1f1f1;
      border-radius: 4px;
    }
  }
  .sidebar {
    width: 200px;
    .direction {
      gap: 8px;
      background-color: #eee;
      padding: 8px;
    }
  }
</style>
