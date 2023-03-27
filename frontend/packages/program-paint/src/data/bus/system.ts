import { navItem } from '@/api/service/system/types';
import { ref } from 'vue';
export const currentNavigation = ref<navItem>({
    "alwaysShow": true,
    "children": [ ],
    "component": "",
    "hidden": false,
    "meta": {
      "title": "首页",
      "icon": "",
      "noCache": false
    },
    "name": "",
    "path": "",
    "redirect": ""
})