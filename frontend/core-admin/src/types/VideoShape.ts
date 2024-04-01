// eslint-disable-next-line max-classes-per-file
import { IType } from "@/interface/shape/IShape";
import { BaseShape } from "./BaseShape";

export class VideoShape extends BaseShape {
  src: string;

  constructor() {
    super(IType.VIDEO);
    this.icon = "filetype-mp4";
    this.src = "";
    this.w = 100;
    this.h = 40;
  }
}
export class DVideoShape extends VideoShape {
  constructor() {
    super();
    this.type = IType.DVIDEO;
  }
}

export default {
  VideoShape
};
