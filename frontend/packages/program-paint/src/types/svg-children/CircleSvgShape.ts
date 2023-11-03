import { SvgEnumType } from '../SvgShape';

/* 线型SVG */
// eslint-disable-next-line import/prefer-default-export
export class CircleSvgShape {
  /* 圆的半径 */
  r: number;

  /* 类型 */
  type: SvgEnumType;

  constructor(r: number) {
    this.r = r;
    this.type = SvgEnumType.CIRCLE;
  }
}
