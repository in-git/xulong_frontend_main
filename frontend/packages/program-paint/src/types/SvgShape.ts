import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';
// eslint-disable-next-line import/no-cycle
import { LineSvgShape } from './svg-children/LineSvgShape';
// eslint-disable-next-line import/no-cycle
import { PathSvgShape } from './svg-children/PathSvgShape';
// eslint-disable-next-line import/no-cycle
import { RectSvgShape } from './svg-children/RectSvgShape';

/* 可创建的SVG的枚举 */
// eslint-disable-next-line no-shadow
export enum SvgEnumType {
  RECT = 'RECT',
  CIRCLE = 'CIRCLE',
  PATH = 'PATH',
  LINE = 'LINE',
}
/* 可设置的子元素的类型 */
export type SvgChildType = PathSvgShape | LineSvgShape | RectSvgShape | null;

export class SvgShape extends BaseShape {
  /* 背景色 */
  fill?: IColor;

  /* 边宽 */
  strokeWidth?: number;

  /* 边的颜色 */
  stroke?: IColor;

  /* 子元素，由于目前仅渲染单个SVG，子元素暂时不继承父元素属性，统一由父元素决定 */
  child: SvgChildType;

  constructor(config?: Partial<BaseShape>) {
    super(IType.SVG);
    this.lockAspectRatio = true;
    this.hasBorder = false;
    this.fill = IColor.BLACK;
    this.strokeWidth = 1;
    this.stroke = IColor.BLACK;
    this.child = null;
    this.icon = 'filetype-svg';
    if (!config) return;
    this.setShape(config);
  }

  /* 设置填充颜色 */
  setSvg(config: Partial<SvgShape>) {
    this.fill = config.fill;
    this.stroke = config.stroke;
    this.strokeWidth = config.strokeWidth;
  }

  /* 设置容器[外部的HTML]的样式 */
  setShape(config: Partial<BaseShape>) {
    // eslint-disable-next-line no-underscore-dangle
    const _config: any = config;
    // eslint-disable-next-line @typescript-eslint/no-this-alias
    const that: any = this;
    // eslint-disable-next-line no-restricted-syntax, guard-for-in
    for (const key in _config) {
      that[key] = _config[key];
    }
  }

  /* 设置子元素的属性 */
  setChild(child: SvgChildType) {
    this.child = child;
  }
}
