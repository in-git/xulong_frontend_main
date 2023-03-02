import { IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';
export class ImageShape extends BaseShape {
    src: string;
    keep: boolean;
    bw: boolean;
    cacheSrc: string;
    constructor() {
        super(IType.IMAGE)
        this.src = "";
        this.keep = false;
        this.bw = false
        this.cacheSrc = ""
        this.w = 60
        this.h = 60
        this.minWidth = 24
        this.minHeight = 24
        this.icon="image-alt"
    }
}

export class DImageShape extends ImageShape {
    constructor() {
        super();
        this.type = IType.DIMAGE
    }
}