import { IType } from "@/interface/shape/IShape";
import { IBorderStyle, IColor } from "@/interface/shape/IStage";
import { BaseShape } from "./BaseShape";
// eslint-disable-next-line import/prefer-default-export
export class RectShape extends BaseShape {
  /* 背景颜色 */
  bgcolor: IColor;

  /* 边框颜色 */
  borderColor: IColor;

  /* 边框类型 */
  borderStyle: IBorderStyle;

  constructor() {
    super(IType.RECT);
    this.bgcolor = IColor.WHITE;
    this.borderColor = IColor.BLACK;
    this.borderStyle = IBorderStyle.SOLID;
    this.icon = "square";
    this.hasBorder = true;
  }
}
