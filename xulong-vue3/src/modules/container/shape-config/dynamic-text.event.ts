import { IShapeProps } from '@/interface/shape/IShape';
export const fullText = (item: IShapeProps) => {
    return item.prefix + item.keyword + item.suffix
}