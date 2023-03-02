import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';

export class Qrcode extends BaseShape {
    src: string;
    text: string;
    size: number;
    bgcolor: IColor;
    textColor: IColor;
    margin: number;
    errorCorrectionLevel: string;
    constructor(type: IType) {
        super(type);
        this.src = ""
        this.text = "123"
        this.size = 40
        this.bgcolor = IColor.WHITE
        this.textColor = IColor.BLACK
        this.margin = 0
        this.errorCorrectionLevel = "H"
        this.icon = ""
    }
}