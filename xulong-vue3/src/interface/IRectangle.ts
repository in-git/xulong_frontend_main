import { IShapeProps } from './IShape';
import { IColor } from './IStage';


/* 矩形类 */
export interface IRect extends IShapeProps {
    backgroundColor: IColor
    hasBorder: boolean
}

export interface ICircle extends IShapeProps {

    /* 圆的半径 */
    raduis: number
}