import { defineStore } from "pinia";

export const userStore = defineStore("user", {
    state: () => {
        return {
            userInfo: {} as any
        };
    },
    persist: true,

});
