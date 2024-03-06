import { useElementBounding } from '@vueuse/core';
import { stageConfig } from '../data/stage';

export const painterConfig = ref({
  allowDrag: false,
});

export const dragPainter = (de: MouseEvent) => {
  if (painterConfig.value.allowDrag) {
    const domRect = {
      x: 0,
      y: 0,
    };
    domRect.x = de.x;
    domRect.y = de.y;

    const mousemove = (me: MouseEvent) => {
      let deltaX = me.x - domRect.x;
      let deltaY = me.y - domRect.y;

      domRect.x = me.x;
      domRect.y = me.y;

      stageConfig.value.x += deltaX / stageConfig.value.scale;
      stageConfig.value.y += deltaY / stageConfig.value.scale;
    };

    const mouseup = () => {
      document.removeEventListener('mousemove', mousemove);
      document.removeEventListener('mouseup', mouseup);
    };

    document.addEventListener('mousemove', mousemove);
    document.addEventListener('mouseup', mouseup);
  }
};
export const toCenter = (el: Ref) => {
  // stageConfig.value.scale = 1;
  nextTick(() => {
    const { width, height } = useElementBounding(el);
    console.log(width.value);

    stageConfig.value.x = (width.value / 2 - stageConfig.value.w / 2) / stageConfig.value.scale;
    stageConfig.value.y =
      (height.value / 2 - (stageConfig.value.h + 48) / 2) / stageConfig.value.scale;
  });
};
