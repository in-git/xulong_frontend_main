import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';

export class Barcode extends BaseShape {
    bgcolor: IColor;
    showText: any;
    text: string;
    lineColor: IColor;
    margin: number;
    src: string;
    constructor(type: IType) {
        super(type);
        this.bgcolor = IColor.WHITE
        this.showText = false
        this.text = "txt"
        this.lineColor = IColor.BLACK
        this.w = 0
        this.h = 0
        this.margin = 0
        this.src = ""
    }
}