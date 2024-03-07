import { COLOR } from '../enum';
import type { DraggableProps } from '../types';
import { Shape } from './BaseShape';

export class Qrcode extends Shape {
  /* 预览图片,在上传的时候需要删除 */
  src: string = '';

  /* 二维码的文本 */
  text: string;

  /* 二维码的大小 */
  size: number;

  backgroundColor: COLOR = COLOR.WHITE;

  /* 里面的颜色 */
  textColor: COLOR = COLOR.BLACK;

  /* 边距 */
  margin: number;

  /* 错误等级 */
  errorCorrectionLevel: string;

  constructor(config: Partial<DraggableProps>) {
    super(config);
    this.text = '1010';
    this.size = 40;
    this.margin = 0;
    this.errorCorrectionLevel = 'H';
    this.icon = '';
    this.w = this.size;
    this.h = this.size;
    this.type = 'qrcode';
    this.lockAspectRatio = true;
    this.handles = ['tr', 'tl', 'bl', 'br'];
    this.src = config.src;
    this.minWidth = 40;
  }
}

/* 动态二维码 */
export class DQrcode extends Qrcode {
  size: number;

  constructor(config: Partial<DraggableProps | Qrcode>) {
    super(config);
    this.size = config.size;
    this.type = 'd-qrcode';
    this.w = config.w || 80;
    this.h = config.h || 80;
  }
}
