import { nanoid } from 'nanoid'
import { rectConfig } from '../shape.config'
import { shapeList } from '../shapes'
import { setHandleScale } from '../stage'
import { unredo } from '../undo.redo'
import { addShape, deleteShapeById } from './shape.actions'
/**
 * todo: 创建一个矩形
 *
 * */
export const createRect = () => {
    rectConfig.id = nanoid()
    addShape(JSON.parse(JSON.stringify(rectConfig)))
}

