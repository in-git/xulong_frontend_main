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

  constructor(config: Partial<DraggableProps | Qrcode>) {
    super(config);

    this.size = config.size;
    this.margin = config.margin;
    this.errorCorrectionLevel = 'H';
    this.icon = '';
    this.w = config.size;
    this.h = config.size;
    this.type = 'qrcode';
    this.lockAspectRatio = true;
    this.text = config.text;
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
