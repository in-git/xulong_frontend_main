import { IShapeProps } from "@/interface/shape/IShape";
import { CSSProperties } from "vue";
/**
 * 注释: svg的样式
 *
 * */
// eslint-disable-next-line import/prefer-default-export
export const svgStyle = (item: IShapeProps): CSSProperties => {
  return {
    width: `${item.w}px`,
    height: `${item.h}px`
  };
};
