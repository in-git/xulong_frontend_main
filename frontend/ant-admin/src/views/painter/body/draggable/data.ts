import type { CSSProperties } from 'vue';
import type { Text } from '../../types/klass/Text';
import type { DraggableProps } from '../../types/types';

export const getTextStyle = (config: Text | DraggableProps): CSSProperties => {
  console.log(config.wrap);

  return {
    fontSize: `${config.fontSize}px`,
    background: config.backgroundColor,
    color: config.color,
    textDecoration: config.decoration,
    fontWeight: !config.bold ? '400' : '600',
    whiteSpace: config.wrap ? 'pre-wrap' : 'nowrap',
    overflow: config.overflow ? 'visible' : 'hidden',
    wordBreak: 'break-all',
  };
};
export const editText = (config: DraggableProps) => {
  config.edit = !config.edit;
  config.draggable = false;
  config.resizable = false;
};
