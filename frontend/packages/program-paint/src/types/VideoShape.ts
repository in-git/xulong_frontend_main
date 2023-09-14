import { IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';
export class VideoShape extends BaseShape {
    src: string;
    constructor() {
        super(IType.VIDEO);
        this.icon = "filetype-mp4"
        this.src = ""
        this.w=100
        this.h=40
    }
}