import { defineStore } from "pinia";

export const systemStore = defineStore("system", {
    state: () => {
        return {
            /* 用户的token */
            token: ""
        };
    },
    persist: true,
});
