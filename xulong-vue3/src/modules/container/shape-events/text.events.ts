import { IShapeProps } from '@/interface/shape/IShape';
import { findShapeById } from '@/store/events/shape.actions';
import { getTextDomRect } from '@/utils/canvas.utils';
/**
 * todo: 字体组件失焦触发
 *
 * */
export const onTextBlur = (id: string) => {
    var current = findShapeById(id)
    var dom = document.getElementById(id) as HTMLElement
    current.edit = false
    current.text = dom.innerText
}

/**
 * todo: 文字输入时，自动检测宽高
 *
 * */
export const onTextInput = (id:string)=>{
    var current = findShapeById(id)
}

/**
 * todo: 每次输入重新计算字体宽高
 *
 * */
const calcFont = (component:IShapeProps)=>{
    var rect = getTextDomRect(component.text)
}