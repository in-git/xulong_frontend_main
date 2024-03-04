import { stageConfig } from '../data/stage';

export const painterConfig = ref({
  allowDrag: false,
  scale: 1,
});

export const onMousedown = (de: MouseEvent) => {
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

      stageConfig.value.x += deltaX / painterConfig.value.scale;
      stageConfig.value.y += deltaY / painterConfig.value.scale;
    };

    const mouseup = () => {
      document.removeEventListener('mousemove', mousemove);
      document.removeEventListener('mouseup', mouseup);
    };

    document.addEventListener('mousemove', mousemove);
    document.addEventListener('mouseup', mouseup);
  }
};
