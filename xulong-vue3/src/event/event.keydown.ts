import { createRect } from '@/store/events/shape.create';
import { unredo } from '@/store/undo.redo';
import { mutipleSelectMode, selectSet } from '../store/shapes';


/* 创建组件的映射 */
let keyMap: any = {
    /* 渲染矩形 */
    r() {
        createRect()
    }
}
/**
 * todo:全局快捷键
 *
 * */

var keydown = (e: KeyboardEvent) => {


    if (e.ctrlKey) {   /* 多选模式 */
        if (!mutipleSelectMode.value) {
            mutipleSelectMode.value = !mutipleSelectMode.value;
        }

        e.preventDefault();
        !!keyMap[e.key] && keyMap[e.key]();

        /* 车系哦啊 */
        if (e.key === 'z') {
            console.log("撤销");
            unredo.redo()
        }
        if (e.key === 'y') {
            console.log("反撤销");
            unredo.undo()
        }

    }
    if (e.key === 'Escape') {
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
