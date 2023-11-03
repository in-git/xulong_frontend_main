<template>
  <div>
    <x-collapse expand :title="t['对齐']">
      <PositionAlign />
      <div class="text-12 text-666">{{ t['分布'] }}</div>
      <div class="flex px-16">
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
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
  import { findShapeById } from '@/store/events/shape.actions';
  import { selectSet, dragBoxConfig } from '@/data/bus/shapes';
  import { stageConfig } from '@/data/bus/stage';
  import { ref } from 'vue';
  import translate from '@/hook/useTranslate';
  import XCollapse from '@/components/collapse/index.vue';
  import XIcon from '@/components/icons/index.vue';
  import PositionAlign from './PositionAlign.vue';

  const t = translate('模板模块');

  const alignList = ref([
    {
      icon: 'columns-gap',
      desc: t.value['水平平均分布'],
      event() {
        const selectItems = Array.from(selectSet.value);

        const dw = Math.floor(
          dragBoxConfig.value.width / stageConfig.value.scale
        );
        const dl = dragBoxConfig.value.left / stageConfig.value.scale;

        const totalMax =
          dw -
          selectItems.reduce((acc, id) => {
            // eslint-disable-next-line no-return-assign
            return (acc += findShapeById(id).w);
          }, 0);
        const { length } = selectItems;
        for (let index = 0; index < length; index += 1) {
          const current = findShapeById(selectItems[index]);
          current.x = (dw / length) * index + dl + totalMax / length / 2;
        }
      },
    },
    {
      icon: 'columns',
      desc: t.value['垂直平均分布'],
      event() {
        const selectItems = Array.from(selectSet.value);

        const dh = Math.floor(
          dragBoxConfig.value.height / stageConfig.value.scale
        );
        const dt = dragBoxConfig.value.top / stageConfig.value.scale;

        const totalMax =
          dh -
          selectItems.reduce((acc, id) => {
            // eslint-disable-next-line no-return-assign
            return (acc += findShapeById(id).h);
          }, 0);
        const { length } = selectItems;
        for (let index = 0; index < length; index += 1) {
          const current = findShapeById(selectItems[index]);
          current.y = (dh / length) * index + dt + totalMax / length / 2;
        }
      },
    },
  ]);
</script>
