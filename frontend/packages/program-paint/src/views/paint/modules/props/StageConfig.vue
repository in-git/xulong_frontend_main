<template>
  <div>
    <x-collapse expand :title="t['画布配置']" class="px-16">
      <a-space class="flex justify-between" fill>
        <div class="text-12 text-999">{{ t['背景颜色'] }}</div>
        <ColorPicker v-model="stageConfig.backgroundColor"></ColorPicker>
      </a-space>

      <a-space class="mt-8" size="medium">
        <a-button shape="circle" size="mini" @click="setPerfectScale">
          <icon-paste />
        </a-button>
        <a-button shape="circle" size="mini" @click="stageConfig.scale = 1">
          <icon-original-size />
        </a-button>
        <a-button shape="circle" size="mini" @click="setChildCenter">
          <icon-refresh />
        </a-button>
      </a-space>
    </x-collapse>

    <x-collapse :title="t['其他配置']" expand class="px-16">
      <div class="flex justify-between flex-wrap">
        <!-- 是否显示标尺 -->
        <a-checkbox v-model="stageConfig.showRule">
          <span class="text-12 text-999">{{ t['标尺'] }}</span>
        </a-checkbox>
        <!-- 显示坐标信息 -->
        <a-checkbox v-model="stageConfig.showSubline">
          <span class="text-12 text-999">{{ t['辅助线'] }}</span>
        </a-checkbox>
        <!-- 镂空手柄 -->
        <a-checkbox v-model="stageConfig.ghostHandle">
          <span class="text-12 text-999">{{ t['镂空手柄'] }}</span>
        </a-checkbox>
        <a-checkbox v-model="stageConfig.showOutline">
          <span class="text-12 text-999">dashed</span>
        </a-checkbox>
      </div>
    </x-collapse>
    <!-- <a-modal
      v-model:visible="modal.visiable"
      @ok="clear"
      :title="t['警告']"
      :ok-text="t['确定']"
      :cancel-text="t['取消']"
    >
      {{ t["将会清空画布"] }}
    </a-modal> -->
  </div>
</template>

<script lang="ts" setup>
  import {
    setChildCenter,
    setGhostHandle,
    setPerfectScale,
    stageConfig,
  } from '@/data/bus/stage';
  import XCollapse from '@/components/collapse/index.vue';
  import { watch } from 'vue';
  import translate from '@/hook/useTranslate';
  import ColorPicker from '../components/color-picker/ColorPicker.vue';

  const t = translate('模板模块');

  watch(stageConfig.value, () => {
    setGhostHandle(stageConfig.value.ghostHandle);
  });
</script>
