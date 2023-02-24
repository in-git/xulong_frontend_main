import { defineStore } from "pinia";

export const systemStore = defineStore("system", {
    state: () => {
        return {
            token: ""
        };
    },
    persist: true,
});
