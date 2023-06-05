import { CSSProperties } from 'vue';
import { IShapeProps } from '@/interface/shape/IShape';
/**
 * todo: svg的样式
 *
 * */
export const svgStyle = (item: IShapeProps ):CSSProperties => {
    return {
        width: item.w + 'px',
        height: item.h + 'px',
        border: item.hasBorder ? "1px solid !important" : "none",
        borderColor: item.borderColor || "#000",
    }
}