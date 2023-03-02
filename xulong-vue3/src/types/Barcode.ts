import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';

export class Barcode extends BaseShape {
    bgcolor: IColor;
    showText: any;
    text: string;
    lineColor: IColor;
    margin: number;
    src: string;
    constructor() {
        super(IType.BARCODE);
        this.bgcolor = IColor.WHITE
        this.showText = false
        this.text = "txt"
        this.lineColor = IColor.BLACK
        this.margin = 0
        this.src = ""
    }
}

export class DBarcode extends Barcode{
    constructor(){
        super();
        this.type =IType.DBARCODE
        this.icon="qr-code"
    }
}