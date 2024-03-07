import { splitRectangle } from '@/utils/data/math';
import { currentStage, screenList } from '@/views/painter/data/components';
import { stageConfig } from '@/views/painter/data/stage';
import { Shape } from '@/views/painter/types/klass/BaseShape';
import { nanoid } from 'nanoid';

export interface ScreenType {
  count?: number;
  type: string;
  row: number;
  column: number;
}
export const screenTypes: ScreenType[] = [
  {
    count: 1,
    type: 'normal',
    row: 1,
    column: 1,
  },
  {
    count: 2,
    type: 'horizontal',
    row: 2,
    column: 1,
  },
  {
    type: 'vertical',
    row: 1,
    column: 2,
    count: 2,
  },
];
export const createScreen = (screen: ScreenType) => {
  const rectangles = splitRectangle(
    stageConfig.value.w,
    stageConfig.value.h,
    screen.column,
    screen.row,
  );
  screenList.value = [];
  rectangles.forEach((e, i) => {
    screenList.value.push(
      new Shape({
        id: nanoid(8),
        w: e.width,
        h: e.height,
        x: e.x,
        y: e.y,
      }),
    );
  });

  currentStage.value = screenList.value[0];
  console.log(currentStage.value);

  currentStage.value.active = true;
};
