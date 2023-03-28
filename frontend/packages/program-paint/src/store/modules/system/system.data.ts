import { nanoid } from 'nanoid';

export const navItemData ={
    leftNav: [
        {
            title: "动态属性",
            // component: "dynamicShapeContainer",
            component: "DynamicShapeContainer",
            active: true,
            id: nanoid(),
            sort: 1
        },
        {
            title: "图层配置",
            component: "SidebarLayer",
            active: false,
            id: nanoid(),
            sort: 2
        },
        {
            title: "模板列表",
            component: "SidebarAsstes",
            active: false,
            id: nanoid(),
            sort: 3
        },
    ],
    rightNav: [
        {
            title: "模板属性",
            component: "StageConfig",
            active: true,
            id: nanoid(),
            sort: 4
        },
        {
            title: "组件配置",
            component: "PropsConfig",
            active: false,
            id: nanoid(),
            sort: 5
        },
    ],
}