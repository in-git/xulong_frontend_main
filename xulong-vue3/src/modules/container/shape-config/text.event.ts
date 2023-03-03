import { filterBoolean } from '../../../utils/utils';
import { IShapeProps } from '@/interface/shape/IShape';
import { findShapeById } from '@/store/events/shape.actions';
import { getTextDomRect } from '@/utils/dom.utils';
import { CSSProperties, nextTick } from 'vue';
/**
 * todo: 字体组件失焦触发
 *
 * */
export const onTextBlur = (id: string) => {
    var current = findShapeById(id)
    if (!current) return
    var dom = document.getElementById(id) as HTMLElement
    current.edit = false
    current.text = dom.innerText


}

/**
 * todo: 文字输入时，自动检测宽高
 *
 * */
export const onTextKeyDown = (id: string) => {
    // var current = findShapeById(id)
    // var dom = document.getElementById(id) as HTMLElement
    // current.text = dom.innerText

}

/**
 * todo: 每次输入重新计算字体宽高
 *
 * */
const calcFont = (textConfig: IShapeProps) => {
    var rect = getTextDomRect(textConfig.text)
    if (rect.width > textConfig.w) {
        textConfig.w = rect.width
    }
    return textConfig
}


/**
 * todo: 字体样式
 *
 * */
export const getTextStyle = (item: IShapeProps): CSSProperties => {
    console.log(item.wordWrap?"break-word":"normal");

    return {
        backgroundColor: item.bgcolor,
        fontSize: item.fontSize + "px",
        color: item.textColor,
        lineHeight: item.lineHeight + "px",
        overflow: filterBoolean(item.overflow, 'hidden'),
        whiteSpace: item.wrap,
        fontStyle: item.fontStyle,
        fontWeight: item.bold ? 600 : 400,
        textDecoration: item.decoration,
        verticalAlign: item.verticalAlign,
        wordBreak:item.wordWrap?"break-all":"normal"
    };
};

/**
 * todo: 当文本聚焦，禁止框选
 *
 * */
export const onTextFocus = (id: string) => {
    // dragBoxConfig.value.show = false
}
