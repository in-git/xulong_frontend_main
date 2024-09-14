import { BaseShape } from './BaseShape';
import { IType } from './IShape';
import { IColor, IBorderStyle } from './IStage';

export class VideoShape extends BaseShape {
  src: string;

  constructor() {
    super(IType.VIDEO);
    this.icon = 'filetype-mp4';
    this.src = '';
    this.w = 100;
    this.h = 40;
    this.borderColor = IColor.BLACK;
    this.icon = 'square';
    this.hasBorder = true;
  }
}
export class DVideoShape extends VideoShape {
  constructor() {
    super();
    this.type = IType.DVIDEO;
  }
}
