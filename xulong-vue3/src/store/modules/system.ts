import { nanoid } from 'nanoid';
import { defineStore } from "pinia";

export const systemStore = defineStore("system", {
    state: () => {
        return {
            leftNav: [
                {
                    title: "图层",
                    component: "SidebarLayer",
                    active: true,
                    id: nanoid(),
                    sort: 1
                },
                {
                    title: "资源",
                    component: "SidebarAsstes",
                    active: false,
                    id: nanoid(),
                    sort: 2
                },
            ],
            rightNav: [
                {
                    title: "常用配置",
                    component: "StageConfig",
                    active: true,
                    id: nanoid(),
                    sort: 3
                },
                {
                    title: "组件配置",
                    component: "PropsConfig",
                    active: false,
                    id: nanoid(),
                    sort: 4
                },
            ],

            /* 开局提示信息 */
            showTips: false
        };
    },
    persist: true,
});
