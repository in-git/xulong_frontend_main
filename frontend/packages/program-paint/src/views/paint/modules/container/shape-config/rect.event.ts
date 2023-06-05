import { CSSProperties } from "vue";
import { IShapeProps } from "@/interface/shape/IShape";
export const rectStyle = (item: IShapeProps): CSSProperties => {
  return {
    backgroundColor: item.bgcolor,
    border: item.hasBorder ? "1px solid !important" : "none",
    borderColor: item.borderColor || "#000",
  };
};
