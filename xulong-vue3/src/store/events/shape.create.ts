import { stageConfig } from '../static/stage';
import { nanoid } from 'nanoid'
import { rectConfig } from '../static/shape.config'
import { addShape,  getMaxIndex } from './shape.actions'
/**
 * todo: 创建一个矩形
 *
 * */
export const createRect = () => {
    rectConfig.id = nanoid()
    rectConfig.z = getMaxIndex() + 1
    rectConfig.x = stageConfig.value.w / 2 - rectConfig.w / 2
    rectConfig.y = stageConfig.value.h / 2 - rectConfig.h / 2
    addShape(JSON.parse(JSON.stringify(rectConfig)))
}

