import { CSSProperties } from 'vue';
import { IShapeProps } from '@/interface/shape/IShape';
export const rectStyle = (item: IShapeProps): CSSProperties => {
    return {
        backgroundColor: item.bgcolor,
        borderColor: item.borderColor
    }
}