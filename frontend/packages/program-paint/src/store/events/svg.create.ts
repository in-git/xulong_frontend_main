import { SvgShape } from '@/types/SvgShape';
import { IColor } from '@/interface/shape/IStage';
import { RectSvgShape } from '@/types/svg-children/RectSvgShape';
import { CircleSvgShape } from '@/types/svg-children/CircleSvgShape';
import { PathSvgShape } from '@/types/svg-children/PathSvgShape';
import { createShape } from './shape.create';

/* 创建矩形 */
export const createSvgRect = () => {
  const svgConfig = new SvgShape({
    lockAspectRatio: false,
    hasBorder: false,
  });
  svgConfig.setSvg({
    fill: IColor.WHITE,
    strokeWidth: 1,
    stroke: IColor.BLACK,
  });
  const rect = new RectSvgShape();
  svgConfig.setChild(rect);
  createShape(svgConfig);
};
/* 创建圆形 */
export const createSvgCircle = () => {
  const svgConfig = new SvgShape({
    lockAspectRatio: true,
    hasBorder: false,
    w: 30,
    h: 30,
  });
  svgConfig.setSvg({
    fill: IColor.WHITE,
    stroke: IColor.BLACK,
  });
  const circle = new CircleSvgShape(svgConfig.w);
  svgConfig.setChild(circle);
  createShape(svgConfig);
};

/*
注释:
    child:内部SVG的属性
    后面的参数均为配置父容器的属性
*/
export const createSvgPath = (
  child: PathSvgShape | string,
  w = 30,
  h = 30,
  lockAspectRatio = true
) => {
  const svgConfig = new SvgShape({
    lockAspectRatio,
    w,
    h,
  });
  const pathSvg = new PathSvgShape(child);
  svgConfig.setChild(pathSvg);
  createShape(svgConfig);
};
