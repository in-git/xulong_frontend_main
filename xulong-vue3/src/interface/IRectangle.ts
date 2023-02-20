import { NodeConfig } from 'konva/lib/Node';
import { IColor } from './IStage';

export interface IRect extends NodeConfig {
    backgroundColor: IColor
    hasBorder: boolean
}