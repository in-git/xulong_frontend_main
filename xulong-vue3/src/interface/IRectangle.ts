import { IColor } from './IStage';
import { IShapeProps } from './IShape';

export interface IRect extends IShapeProps {
    backgroundColor: IColor
    hasBorder: boolean
}