import lrPng from "@/assets/image/lr.png";
import tbPng from "@/assets/image/tb.png";
import whole from "@/assets/image/whole.png";
import { currentStage, stageConfig, stageObject } from "@/data/bus/stage";
import { useCloned } from "@vueuse/core";

export type IDirection = {
  image: string;
  direction: "0" | "1" | "2";
  split: any;
};

type IRatio = {
  w: number;
  h: number;
  alias: "a" | "b";
};
const split = (arr: IRatio[]) => {
  const obj = useCloned(stageObject).cloned.value;
  arr.forEach((e) => {
    obj.w = e.w;
    obj.h = e.h;
    obj.alias = e.alias;

    stageConfig.value.subs.push(obj);
  });
  // eslint-disable-next-line prefer-destructuring
  stageConfig.value.subs.forEach((v, i) => {
    if (i === 0) {
      currentStage.value = v;
    }
  });
  // currentStage.value = stageConfig.value.subs[0]!;
};
export const directions: IDirection[] = [
  {
    image: whole,
    direction: "0",
    split(w: number, h: number) {
      split([
        {
          w,
          h,
          alias: "a"
        }
      ]);
    }
  },
  {
    image: lrPng,
    direction: "1",
    split(w: number, h: number) {
      split([
        {
          w: w / 2,
          h,
          alias: "a"
        },
        {
          w: w / 2,
          h,
          alias: "b"
        }
      ]);
    }
  },
  {
    image: tbPng,
    direction: "2",
    split(w: number, h: number) {
      split([
        {
          w,
          h: h / 2,
          alias: "a"
        },
        {
          w,
          h: h / 2,
          alias: "b"
        }
      ]);
    }
  }
];
export const splitScreen = (w: number, h: number) => {
  directions[stageConfig.value.split]?.split(w, h);
};
