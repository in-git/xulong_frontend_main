import { COLOR } from '../enum';
import type { DraggableProps } from '../types';
import { Shape } from './BaseShape';

export class Barcode extends Shape {
  /* 背景颜色 */
  bgcolor: COLOR = COLOR.BLACK;

  /* 是否显示文字 */
  showText: any;

  /* 文本 */
  text: string;

  /* 线条颜色 */
  textColor: COLOR;

  /* 边距 */
  margin: number;

  /* 预览图，上传时需要清除 */
  src: string;

  constructor(config: Partial<DraggableProps>) {
    super(config);

    this.type = 'barcode';
    this.margin = 0;

    this.bgcolor = config.bgcolor;
    this.showText = config.showText;
    this.textColor = config.textColor;
    this.text = config.text;
    this.src = config.src;
    this.w = config.w || 80;
    this.h = config.h || 20;
    this.lockAspectRatio = true;
  }
}
/* 动态条形码 */
export class DBarcode extends Barcode {
  constructor(config: Partial<DraggableProps>) {
    super(config);
    this.type = 'd-barcode';
  }
}
