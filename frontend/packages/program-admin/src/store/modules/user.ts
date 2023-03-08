import { defineStore } from "pinia";
/* 当组件修改这里值时,会存储到本地 */
export const userStore = defineStore("user", {

    state: () => {
        return {
            token: "",
            userInfo: null as any
        };
    },
    persist: {
        enabled: true,
        strategies: [
            { storage: localStorage, }
        ],
    },
});
