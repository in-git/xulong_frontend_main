import { IColor } from '@/interface/shape/IStage';

export enum SvgEnumType {
    RECT = "RECT"
}

export type SvgType = { x: number; y: number; w: number; h: number; type: SvgEnumType | null; }
export class SvgConfig {
    x: number;
    y: number;
    w: number;
    h: number;
    fill: IColor;
    type: SvgEnumType | null;
    constructor(config: SvgType) {
        this.x = config.x;
        this.y = config.y;
        this.w = config.w;
        this.h = config.h;
        this.fill = IColor.BLACK;
        this.type = config.type;
    }
}
