import { BORDER_STYLE, COLOR } from '../enum';
import type { DraggableProps } from '../types';
import { Shape } from './BaseShape';

export class Rect extends Shape {
  /* 背景颜色 */
  backgroundColor: COLOR = COLOR.TRANSPARENT;
  borderColor: COLOR = COLOR.BLACK;
  /* 边框类型 */
  borderStyle: BORDER_STYLE = BORDER_STYLE.SOLID;

  constructor(config: Partial<DraggableProps>) {
    super(config);
    this.type = 'rect';
    this.backgroundColor = COLOR.WHITE;
  }
}
