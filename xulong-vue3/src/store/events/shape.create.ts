import { IShapeProps } from '@/interface/shape/IShape';
import { stageConfig } from '../static/stage';
import { nanoid } from 'nanoid'
import { rectConfig,textConfig } from '../static/shape.config'
import { addShape, getMaxIndex } from './shape.actions'
import { IType } from '@/interface/shape/IStage';
/**
 * todo: 创建一个矩形
 *
 * */
export const createRect = () => {
    rectConfig.type = IType.RECT
    createShape(rectConfig)
}
/* 创建公共类型 */
export const createShape = (config: IShapeProps) => {
    config.x = stageConfig.value.w / 2 - rectConfig.w / 2
    config.y = stageConfig.value.h / 2 - rectConfig.h / 2
    config.id = nanoid()
    config.z = getMaxIndex() + 1
    addShape(JSON.parse(JSON.stringify(config)))
}

/* 创建文本类型 */
export const createText = () => {
    createShape(textConfig)
}