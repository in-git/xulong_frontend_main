import { IShapeProps } from "@/interface/shape/IShape";
import { CSSProperties } from "vue";

// eslint-disable-next-line import/prefer-default-export
export const rectStyle = (item: IShapeProps): CSSProperties => {
  return {
    backgroundColor: item.bgcolor
  };
};
