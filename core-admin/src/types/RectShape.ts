import { IType } from "@/interface/IShape";
import { IBorderStyle, IColor } from "@/interface/IStage";
import { BaseShape } from "./BaseShape";

export class RectShape extends BaseShape {
  /* 背景颜色 */
  bgcolor: IColor;

  /* 边框颜色 */
  borderColor: IColor;

  /* 边框类型 */
  borderStyle: IBorderStyle;

  constructor() {
    super();
    this.type = IType.RECT;
    this.bgcolor = IColor.WHITE;
    this.borderColor = IColor.BLACK;
    this.borderStyle = IBorderStyle.SOLID;
    this.hasBorder = true;
  }
}
