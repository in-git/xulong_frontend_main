<template>
  <div class="px-16">
    <div class="text-12 text-666">{{ t['对齐'] }}</div>
    <div
      :disabled="!dragBoxConfig.show"
      has-border
      class="flex justify-between"
    >
      <template v-for="(item, key) in alignList" :key="key">
        <a-tooltip :content="item.desc">
          <x-icon
            :key="item.icon"
            :name="item.icon"
            class="cursor-pointer"
            @click="item.event()"
          ></x-icon>
        </a-tooltip>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { findShapeById } from '@/store/events/shape.actions';
  import { ref } from 'vue';
  import { stageConfig } from '@/data/bus/stage';
  import { selectSet, dragBoxConfig } from '@/data/bus/shapes';
  import translate from '@/hook/useTranslate';
  import XIcon from '@/components/icons/index.vue';

  const t = translate('模板模块');
  const alignList = ref([
    {
      icon: 'align-top',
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
      icon: 'align-bottom',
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
      icon: 'align-start',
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
      icon: 'align-end',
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
      icon: 'align-center',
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
      icon: 'align-middle',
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
