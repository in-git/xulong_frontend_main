import { defineStore } from "pinia";
import { navItemData } from './system.data';

export const systemStore = defineStore("system", {
    state: () => {
        return {
            ...navItemData,
            /* 开局提示信息 */
            showTips: true,
            tableConfig: {
                stripe: true,
                bordered: true,
                hoverable: true,
                // size: 'mini',
                tableLayoutFixed: false,
                showHeader: true,
                columnResizable: true,
                stickyHeader: true
            },
            pagination: {
            },
        };
    },
    persist: true,
});
