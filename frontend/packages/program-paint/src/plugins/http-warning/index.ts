import { ref } from 'vue';
type httpWarningConfig = {
    show: boolean,
    title: string,
    content: any,
    /* 显示大遮罩 */
    mask?: boolean
}
export let httpWarningConfig = ref<httpWarningConfig>({
    show: false,
    title: "",
    content: null,
    mask: true
})
export let setHttpWarning = (title: string, content: any, config?: httpWarningConfig) => {
    httpWarningConfig.value = {
        title,
        content,
        show: true,
        ...config
    }
}