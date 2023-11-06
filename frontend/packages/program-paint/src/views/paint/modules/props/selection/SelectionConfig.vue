<template>
  <div>
    <x-collapse expand :title="t['对齐']">
      <div class="px-16">
        <div
          :disabled="!dragBoxConfig.show"
          has-border
          class="flex justify-between"
        >
          <template v-for="(item, key) in alignList" :key="key">
            <a-tooltip :content="item.desc">
              <div class="icon-image">
                <img
                  width="24"
                  :src="item.icon"
                  class="cursor-pointer"
                  @click="item.event()"
                />
              </div>
            </a-tooltip>
          </template>
        </div>
      </div>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
  import { findShapeById } from '@/store/events/shape.actions';
  import { selectSet, dragBoxConfig } from '@/data/bus/shapes';
  import { stageConfig } from '@/data/bus/stage';
  import { ref, markRaw } from 'vue';
  import translate from '@/hook/useTranslate';
  import XCollapse from '@/components/collapse/index.vue';
  import { IconMenu } from '@arco-design/web-vue/es/icon';
  import top from '@/assets/image/top.png';
  import left from '@/assets/image/left.png';
  import bottom from '@/assets/image/bottom.png';
  import right from '@/assets/image/right.png';
  import center from '@/assets/image/center.png';
  import middle from '@/assets/image/middle.png';
  import PositionAlign from './PositionAlign.vue';

  const t = translate('模板模块');

  const alignList = ref([
    {
      icon: top,
      desc: t.value['顶部对齐'],
      event() {
        const selectItems = Array.from(selectSet.value);
        selectItems.forEach((id) => {
          const current = findShapeById(id);
          current.y = dragBoxConfig.value.top / stageConfig.value.scale;
        });
      },
    },
    {
      icon: bottom,
      desc: t.value['底部对齐'],
      event() {
        const selectItems = Array.from(selectSet.value);
        selectItems.forEach((id) => {
          const current = findShapeById(id);
          current.y =
            dragBoxConfig.value.top / stageConfig.value.scale +
            dragBoxConfig.value.height / stageConfig.value.scale -
            current.h;
        });
      },
    },
    {
      icon: left,
      desc: t.value['左对齐'],
      event() {
        const selectItems = Array.from(selectSet.value);
        selectItems.forEach((id) => {
          const current = findShapeById(id);
          current.x = dragBoxConfig.value.left / stageConfig.value.scale;
        });
      },
    },
    {
      icon: right,
      desc: t.value['右对齐'],
      event() {
        const selectItems = Array.from(selectSet.value);
        selectItems.forEach((id) => {
          const current = findShapeById(id);
          current.x =
            dragBoxConfig.value.left / stageConfig.value.scale +
            dragBoxConfig.value.width / stageConfig.value.scale -
            current.w;
        });
      },
    },
    {
      icon: center,
      desc: t.value['水平居中'],
      event() {
        const selectItems = Array.from(selectSet.value);
        selectItems.forEach((id) => {
          const current = findShapeById(id);
          current.x =
            dragBoxConfig.value.left / stageConfig.value.scale +
            (dragBoxConfig.value.width / stageConfig.value.scale - current.w) /
              2;
        });
      },
    },
    {
      icon: middle,
      desc: t.value['垂直居中'],
      event() {
        const selectItems = Array.from(selectSet.value);
        selectItems.forEach((id) => {
          const current = findShapeById(id);
          current.y =
            dragBoxConfig.value.top / stageConfig.value.scale +
            (dragBoxConfig.value.height / stageConfig.value.scale - current.h) /
              2;
        });
      },
    },
  ]);
</script>

<style lang="scss">
  .icon-image {
    width: 26px;
    height: 26px;
    display: flex;
    align-items: center;
    justify-content: center;
    &:hover {
      background-color: #eee;
    }
  }
</style>
