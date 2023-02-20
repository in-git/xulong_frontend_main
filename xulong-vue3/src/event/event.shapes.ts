import { currentShapeType, createRect, mutipleSelectMode, selectSet } from './../store/shapes';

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
    if (e.ctrlKey) {   /* 多选模式 */
        if (!mutipleSelectMode.value)
            mutipleSelectMode.value = !mutipleSelectMode.value;
        e.preventDefault()
        !!keyMap[e.key] && keyMap[e.key]()
    }
    if (e.key === 'Escape') {
        /* 取消当前的选择图形 */
        currentShapeType.value = ''
        /* 取消多选列表 */
        selectSet.value.clear()
    }

}
/**
 * todo: 键盘弹起释放事件
 *
 * */
const keyup = (e: KeyboardEvent) => {
    /*ctrlKey键多选 */
    if (!e.ctrlKey && mutipleSelectMode.value) {
        /* 多选模式 */
        mutipleSelectMode.value = false
    }
}
/* 键盘按下的快捷键 */
window.addEventListener("keydown", keydown)
window.addEventListener("keyup", keyup)
