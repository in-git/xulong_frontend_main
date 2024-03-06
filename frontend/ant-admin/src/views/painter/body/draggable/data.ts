import type { CSSProperties } from 'vue';
import type { Text } from '../../types/klass/Text';
import type { DraggableProps } from '../../types/types';

export const getTextStyle = (config: Text | DraggableProps): CSSProperties => {
  return {
    fontSize: `${config.fontSize}px`,
    background: config.backgroundColor,
    color: config.color,
  };
};
export const editText = (config: DraggableProps) => {
  config.edit = !config.edit;
  config.draggable = false;
  config.resizable = false;
};
