import lrPng from '@/assets/image/lr.webp';
import wholePng from '@/assets/image/no-spilt.webp';
import tbPng from '@/assets/image/tb.webp';

import { useCloned } from '@vueuse/core';
import { stageObject, stageConfig, currentStage } from '../../data/stage';

export type IDirection = {
  image: string;
  direction: '0' | '1' | '2';
  split: any;
};

type IRatio = {
  w: number;
  h: number;
  alias: 'a' | 'b';
};
const split = (arr: IRatio[]) => {
  arr.forEach(e => {
    const obj = useCloned(stageObject).cloned.value;
    obj.w = e.w;
    obj.h = e.h;
    obj.alias = e.alias;

    stageConfig.value.subs.push(obj);
  });

  if (!currentStage.value.lcd) {
    // eslint-disable-next-line prefer-destructuring
    currentStage.value = stageConfig.value.subs[0];
  } else {
    // eslint-disable-next-line prefer-destructuring
    currentStage.value = stageConfig.value.subs[0];
    currentStage.value.lcd = true;
  }
};
export const directions: IDirection[] = [
  {
    image: wholePng,
    direction: '0',
    split(w: number, h: number) {
      split([
        {
          w,
          h,
          alias: 'a',
        },
      ]);
    },
  },
  {
    image: lrPng,
    direction: '1',
    split(w: number, h: number) {
      split([
        {
          w: w / 2,
          h,
          alias: 'a',
        },
        {
          w: w / 2,
          h,
          alias: 'b',
        },
      ]);
    },
  },
  {
    image: tbPng,
    direction: '2',
    split(w: number, h: number) {
      split([
        {
          w,
          h: h / 2,
          alias: 'a',
        },
        {
          w,
          h: h / 2,
          alias: 'b',
        },
      ]);
    },
  },
];
export const splitScreen = (w: number, h: number) => {
  directions[stageConfig.value.split]?.split(w, h);
};
