import { ref, reactive } from 'vue';
export const commandConfig = reactive({
    show: false,
    content: ""
})
export const setCommand = (content: string) => {
    commandConfig.content = content
    commandConfig.show = true
}