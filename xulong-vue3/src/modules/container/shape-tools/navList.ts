import { createText } from './../../../store/events/shape.create';
import { IShapeNavConfigProps, ShapeTypeEnum } from '@/interface/shape/IShape';
import { createRect } from '@/store/events/shape.create';
import { reactive } from 'vue';
/* 导出用于创建导航的矩形图标 */
export const rectNavConfig: IShapeNavConfigProps = {
    icon: "square",
    title: '矩形',
    showIcon: false,
    type: ShapeTypeEnum.rect,
    hotkey: "CTRL + R",
    showSubItems: false,
    event() {
        createRect()
    }
}



/* 导出所有图形的导航,底部工具栏 */
export const allShapeNav = reactive([
    {
        icon: "square",
        title: '矩形',
        showIcon: false,
        type: ShapeTypeEnum.rect,
        hotkey: "CTRL + R",
        showSubItems: false,
        event() {
            createRect()
        }
    },
    {
        icon: "fonts",
        title: '文本',
        showIcon: false,
        type: ShapeTypeEnum.rect,
        hotkey: "CTRL + T",
        showSubItems: false,
        event() {
            createText()
        }

    }
])