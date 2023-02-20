import { createRect, currentShapeType } from './../store/shapes';

/**
 * todo:全局快捷键
 *
 * */
var keydown = (e: KeyboardEvent) => {
    let keyMap: any = {
        /* 渲染矩形 */
        r() {
            currentShapeType.value = 'rect';
            createRect()
        }
    }
    if (e.ctrlKey) {
        e.preventDefault()
        !!keyMap[e.key] && keyMap[e.key]()
    }
    if (e.key === 'Escape') {
        /* 取消当前的选择图形 */
        currentShapeType.value = ''
    }

}
window.addEventListener("keydown", keydown)
