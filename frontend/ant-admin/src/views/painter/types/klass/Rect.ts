import { BORDER_STYLE, COLOR } from '../enum';
import { Shape } from './BaseShape';

export class RectShape extends Shape {
  /* 背景颜色 */
  bgColor: COLOR = COLOR.TRANSPARENT;

  /* 边框类型 */
  borderStyle: BORDER_STYLE = BORDER_STYLE.SOLID;

  constructor() {
    super();
    this.type = 'rect';
  }
}
