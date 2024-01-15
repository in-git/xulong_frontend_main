// eslint-disable-next-line import/no-cycle
import { SvgEnumType } from '../SvgShape';

/* RECT类型 */
// eslint-disable-next-line import/prefer-default-export
export class RectSvgShape {
  type: SvgEnumType;

  constructor() {
    this.type = SvgEnumType.RECT;
  }
}
