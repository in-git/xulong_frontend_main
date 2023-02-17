import { ShapeTypeEnum } from '@/interface/IShape';
import { currentShapeType } from './../store/shapes';

/**
 * todo:全局快捷键
 *
 * */
var keydown = (e: KeyboardEvent) => {
    let keyMap: any = {

        /* 渲染矩形 */
        r() {
            currentShapeType.value = ShapeTypeEnum.rect
        }
    }
    if (e.ctrlKey) {
        e.preventDefault()
        !!keyMap[e.key] && keyMap[e.key]()
        currentShapeType
    }

}
window.addEventListener("keydown", keydown)
