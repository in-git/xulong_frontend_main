import { ref } from "vue";
/* 

*/
type PageType = "login" | "manager" | "upgrade"
export const page = ref<PageType>("login")