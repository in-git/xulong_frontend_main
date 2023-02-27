import { nanoid } from 'nanoid';
import { defineStore } from "pinia";

export const systemStore = defineStore("system", {
    state: () => {
        return {
            leftNav: [
                {
                    title: "图层",
                    component: "SidebarLayer",
                    icon: "layers",
                    active: true,
                    id: nanoid()
                },
                {
                    title: "资源",
                    component: "SidebarAsstes",
                    icon: "cloud",
                    active: false,
                    id: nanoid()
                },
            ],
            rightNav: [
                {
                    title: "常用配置",
                    component: "StageConfig",
                    active: true,
                    id: nanoid()
                },
                {
                    title: "组件配置",
                    component: "PropsConfig",
                    active: false,
                    id: nanoid()
                },
            ]
        };
    },
    persist: true,
});
