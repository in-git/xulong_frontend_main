import { ref, reactive } from 'vue';
export const commandConfig = reactive({
    show: false,
    content: [
        `
谷歌浏览器 [版本 10.0.19045.2604]
支持浏览器的所有命令
        `
    ] as Array<string>
})
export const setCommand = (content: string) => {
    if (!!content) {
        commandConfig.content.push(content)
    }

    commandConfig.show = true
}