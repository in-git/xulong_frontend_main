// eslint-disable-next-line max-classes-per-file
import { IType } from "@/interface/shape/IShape";
import { IColor } from "@/interface/shape/IStage";
import { BaseShape } from "./BaseShape";

export class Barcode extends BaseShape {
  /* 背景颜色 */
  bgcolor: IColor;

  /* 是否显示文字 */
  showText: any;

  /* 文本 */
  text: string;

  /* 线条颜色 */
  textColor: IColor;

  /* 边距 */
  margin: number;

  rotate: number;

  /* 预览图，上传时需要清除 */
  src: string;
  encoding: "code128" | "ean13";

  constructor() {
    super(IType.BARCODE);
    this.bgcolor = IColor.WHITE;
    this.showText = false;
    this.text = "1010";
    this.textColor = IColor.BLACK;
    this.margin = 0;
    this.src = "";
    this.w = 80;
    this.h = 20;
    this.rotate = 0;
    this.encoding = "code128";
    // this.lockAspectRatio = true;
    this.icon = "upc-scan";
    this.handles = ["tr", "tl", "bl", "br"];
  }
}
/* 动态条形码 */
export class DBarcode extends Barcode {
  constructor() {
    super();
    this.type = IType.DBARCODE;
    this.handles = ["tr", "tl", "bl", "br"];
  }
}
