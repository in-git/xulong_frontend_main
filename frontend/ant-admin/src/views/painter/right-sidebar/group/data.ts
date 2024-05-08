import { groupConfig } from '@/views/painter/body/group/data';
import { stageConfig } from '@/views/painter/data/stage';

export const options: KV[] = [
  {
    label: 'Left',
    value: () => {
      groupConfig.value.x = 0;
      groupConfig.value.y = 0;
    },
  },
  {
    label: 'Top center',
    value: () => {
      groupConfig.value.y = 0;
      groupConfig.value.x = stageConfig.value.w / 2 - groupConfig.value.w / 2;
    },
  },
  {
    label: 'Top right',
    value: () => {
      groupConfig.value.y = 0;
      groupConfig.value.x = stageConfig.value.w - groupConfig.value.w;
    },
  },
  {
    label: 'Center left',
    value: () => {
      groupConfig.value.y = stageConfig.value.h / 2 - groupConfig.value.h / 2;
      groupConfig.value.x = 0;
    },
  },
  {
    label: 'Center',
    value: () => {
      groupConfig.value.y = stageConfig.value.h / 2 - groupConfig.value.h / 2;
      groupConfig.value.x = stageConfig.value.w / 2 - groupConfig.value.w / 2;
    },
  },
  {
    label: 'Center right',
    value: () => {
      groupConfig.value.y = stageConfig.value.h / 2 - groupConfig.value.h / 2;
      groupConfig.value.x = stageConfig.value.w - groupConfig.value.w;
    },
  },
  {
    label: 'Bottom left',
    value: () => {
      groupConfig.value.y = stageConfig.value.h - groupConfig.value.h;
      groupConfig.value.x = 0;
    },
  },
  {
    label: 'Bottom center',
    value: () => {
      groupConfig.value.y = stageConfig.value.h - groupConfig.value.h;
      groupConfig.value.x = stageConfig.value.w / 2 - groupConfig.value.w / 2;
    },
  },
  {
    label: 'Bottom right',
    value: () => {
      groupConfig.value.y = stageConfig.value.h - groupConfig.value.h;
      groupConfig.value.x = stageConfig.value.w - groupConfig.value.w;
    },
  },
];
