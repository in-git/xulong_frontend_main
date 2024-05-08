import type { DraggableProps } from '../types';
import { Shape } from './BaseShape';

export class Video extends Shape {
  src: string;
  constructor(config: Partial<DraggableProps>) {
    super(config);
    this.type = 'video';
    this.src = config.src;
  }
}
