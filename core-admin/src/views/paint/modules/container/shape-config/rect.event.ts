import { IShapeProps } from "@/interface/shape/IShape";
import { CSSProperties } from "vue";

export const rectStyle = (item: IShapeProps): CSSProperties => {
  return {
    backgroundColor: item.bgcolor
  };
};
