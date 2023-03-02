import { SvgEnumType } from '../SvgShape';

/* 线型SVG */
export class CircleSvgShape {
    r:number
    type: SvgEnumType;
    constructor(r: number) {
        this.r = r
        this.type = SvgEnumType.CIRCLE
    }
}