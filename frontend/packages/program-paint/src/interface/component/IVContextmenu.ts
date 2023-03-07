export type ContextmenuItemType = {
    title: string,
    exec: (parmas?: any) => any,
    icon: String,
    children?: Array<ContextmenuItemType>,
    expand?: Boolean,
    rightIcon?:string
}
export interface IVContextmenu {
    data: Array<ContextmenuItemType>,
    show: Boolean,
    // 主题
    theme?: String,
    /* 是否有阴影 */
    shadow?: Boolean,
    /* 子菜单是否折叠形式 */
    expand?: Boolean
}