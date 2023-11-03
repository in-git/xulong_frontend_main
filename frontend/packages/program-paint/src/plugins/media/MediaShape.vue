<template>
  <x-drag
    v-if="mediaPlugin"
    class="media-panel"
    :title="t['多媒体']"
    @onClose="mediaPlugin = false"
  >
    <div class="media-list">
      <a-tabs default-active-key="1">
        <a-tab-pane key="1" :title="t['视频']">
          <div class="new-video flex-s flex" @click="newVideo">
            <icon-plus :size="32" />
          </div>
        </a-tab-pane>
        <a-tab-pane key="2" title="SVG">
          <ul class="flex gc-8 mt-16 mx-4">
            <li
              v-for="item in svgList"
              :key="item.title"
              class="flex flex-s flex-col cursor-pointer"
              @click="item.event"
            >
              <img :src="item.src" />
              <div class="text-12 text-555 mt-8">{{ item.title }}</div>
            </li>
          </ul></a-tab-pane
        >
      </a-tabs>
    </div>
  </x-drag>
</template>

<script setup lang="ts">
  import { ref } from 'vue';
  import { importImage } from '@/utils/utils';
  import {
    createSvgCircle,
    createSvgPath,
    createSvgRect,
  } from '@/store/events/svg.create';
  import { arrow, star, triangle } from '@/data/shapes/svg.path';
  import { SvgShape } from '@/types/SvgShape';
  import { PathSvgShape } from '@/types/svg-children/PathSvgShape';
  import { createShape, createVideo } from '@/store/events/shape.create';
  import translate from '@/hook/useTranslate';
  import XDrag from '@/components/drag/index.vue';
  import { mediaPlugin } from '.';

  const t = translate('模板模块');
  const svgList = ref([
    {
      title: t.value['矩形'],
      src: importImage(`/src/assets/svg/rect.svg`),
      event() {
        createSvgRect();
      },
    },
    {
      title: t.value['圆形'],
      src: importImage(`/src/assets/svg/circle.svg`),
      event() {
        createSvgCircle();
      },
    },
    {
      title: t.value['星星'],
      src: importImage(`/src/assets/svg/star.svg`),
      event() {
        const svgConfig = new SvgShape({
          w: 30,
          h: 30,
        });

        const pathSvg = new PathSvgShape({
          d: star,
          w: 40,
          h: 40,
        });
        svgConfig.setChild(pathSvg);

        createShape(svgConfig);
      },
    },
    {
      title: t.value['箭头'],
      src: importImage(`/src/assets/svg/arrow.svg`),
      event() {
        createSvgPath({ d: arrow, w: 45, h: 25 }, 45, 25, false);
      },
    },
    {
      title: t.value['三角形'],
      src: importImage(`/src/assets/svg/triangle.svg`),
      event() {
        createSvgPath({ d: triangle, w: 36, h: 34 });
      },
    },
  ] as any);

  const newVideo = () => {
    createVideo();
  };
</script>

<style lang="scss" scoped>
  .media-panel {
    position: absolute;
    width: 300px;
    height: 400px;
    left: 30%;
    top: calc(50% - 200px);
    border-radius: $radius-small;
    z-index: 50;
    img {
      width: 30px;
      height: 30px;
      object-fit: fill;
    }
    .media-list {
      background-color: #f8f8f8;
      padding: 0 8px;
      height: 100%;
    }
    .header {
      border-bottom: 1px solid #999;
      padding-bottom: 4px;
    }
  }
  .new-video {
    margin-top: 8px;
    width: 64px;
    height: 64px;
    border-radius: $radius-small;
    border: 1px dashed #cccccc;
    cursor: pointer;
    &:hover {
      background-color: #eee;
    }
  }
</style>
