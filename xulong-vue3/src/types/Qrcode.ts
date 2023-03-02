import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';

export class Qrcode extends BaseShape {
    /* 预览图片,在上传的时候需要删除 */
    src: string;
    /* 二维码的文本 */
    text: string;
    /* 二维码的大小 */
    size: number;
    bgcolor: IColor;
    textColor: IColor;
    margin: number;
    errorCorrectionLevel: string;
    constructor() {
        super(IType.QRCODE);
        this.src = ""
        this.text = "123"
        this.size = 40
        this.bgcolor = IColor.WHITE
        this.textColor = IColor.BLACK
        this.margin = 0
        this.errorCorrectionLevel = "H"
        this.icon = ""
        this.w = this.size;
        this.h = this.size;
        this.type = IType.QRCODE
        this.minWidth = 30
        this.minHeight = 30
        this.lockAspectRatio = true
        this.icon = "qr-code"
    }
}

export class DQrcode extends Qrcode {
    constructor() {
        super()
        this.type = IType.DQRCODE
    }
}