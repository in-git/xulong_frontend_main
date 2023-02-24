import { findShapeById } from '@/store/events/shape.actions';
/**
 * todo: 字体组件失焦触发
 *
 * */
export const onTextBlur = (id: string) => {
    var current = findShapeById(id)
    var dom = document.getElementById(id) as HTMLElement
    if (!current) return
    current.edit = false
    current.text = dom.innerText
}