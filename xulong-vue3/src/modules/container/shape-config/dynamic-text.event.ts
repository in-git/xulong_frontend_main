import { IShapeProps } from '@/interface/shape/IShape';
import { showTexteditor } from '@/plugins/dynamic-text-input/dynamic-text.config';
export const fullText = (item: IShapeProps) => {
    return item.prefix + item.keyword + item.suffix
}

export const onEdit = (item: IShapeProps) => {
    showTexteditor.value = true;
    item.edit = true
}