import type { DraggableProps } from '../types';
import { Shape } from './BaseShape';

export class ImageShape extends Shape {
  /* 原图，需要存储到服务器上 */
  src: string;

  /* 是否抖动[请求] */
  keep: boolean = false;

  /* 临时缓存，用于显示抖动等效果 */
  cacheSrc: string = '';

  constructor(config: Partial<DraggableProps | ImageShape>) {
    super(config);
    this.type = 'image';
    this.src = config.src;
  }
}
export class DImageShape extends Shape {
  constructor(config?: Partial<DraggableProps | ImageShape>) {
    super(config);
    this.type = 'd-image';
  }
}
