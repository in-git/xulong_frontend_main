import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';

export class Barcode extends BaseShape {
    /* 背景颜色 */
    bgcolor: IColor;
    /* 是否显示文字 */
    showText: any;
    /* 文本 */
    bartext: string;
    /* 线条颜色 */
    textColor: IColor;
    /* 边距 */
    margin: number;
    /* 预览图，上传时需要清除 */
    src: string;
    constructor() {
        super(IType.BARCODE);
        this.bgcolor = IColor.WHITE
        this.showText = false
        this.bartext = "txt"
        this.textColor = IColor.BLACK
        this.margin = 0
        this.src = ""
        this.w = 80;
        this.h = 20;
        this.lockAspectRatio = true;
        this.icon = "upc-scan"
        this.grid=[10,1]
    }
}
/* 动态条形码 */
export class DBarcode extends Barcode {
    constructor() {
        super();
        this.type = IType.DBARCODE
    }
}