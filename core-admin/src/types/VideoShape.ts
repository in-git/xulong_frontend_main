import { IType } from "@/interface/shape/IShape";
import { BaseShape } from "./BaseShape";

export class VideoShape extends BaseShape {
  src: string;

  constructor() {
    super();
    this.src = "";
    this.type = IType.VIDEO;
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
