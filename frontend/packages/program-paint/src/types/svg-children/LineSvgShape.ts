// eslint-disable-next-line import/no-cycle
import { SvgEnumType } from '../SvgShape';

/* 线型SVG */
// eslint-disable-next-line import/prefer-default-export
export class LineSvgShape {
  /* 起点x */
  x1: number;

  /* 终点y */
  x2: number;

  /* 起点y */
  y1: number;

  /* 终点y */
  y2: number;

  type: SvgEnumType;

  constructor(config: LineSvgShape) {
    this.x1 = config.x1;
    this.x2 = config.x2;
    this.y1 = config.y1;
    this.y2 = config.y2;
    this.type = SvgEnumType.LINE;
  }
}
