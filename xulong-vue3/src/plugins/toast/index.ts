import { ref, reactive } from 'vue';
export const toastConfig = reactive({
    show: false,
    message: "",
    type: "success"
})
/**
 * todo: 显示提示
 *
 * */
let flag: any = null
export const toast = (message: string,) => {
    toastConfig.show = true;
    toastConfig.message = message;
    clearTimeout(flag)
    flag = setTimeout(() => {
        toastConfig.show = false;
    }, 2000);
}