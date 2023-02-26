import { nanoid } from 'nanoid';
import { defineStore } from "pinia";

export const systemStore = defineStore("system", {
    state: () => {
        return {
            leftNav: [
                {
                    title: "图层",
                    component: "sidebar/SidebarLayer.vue",
                    icon: "layers",
                    active: true,
                    id:nanoid()
                },
                {
                    title: "资源",
                    component: "sidebar/SidebarAsstes.vue",
                    icon: "cloud",
                    active: false,
                    id:nanoid()
                },
            ],
            rightNav: [
                {
                    title: "常用配置",
                    component: "props/StageConfig.vue",
                    active: true,
                    id:nanoid()
                },
                {
                    title: "组件配置",
                    component: "props/PropsConfig.vue",
                    active: false,
                    id:nanoid()
                },
            ]
        };
    },
    persist: true,
});
