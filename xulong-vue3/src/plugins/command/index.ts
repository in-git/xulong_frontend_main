import { ref, reactive } from 'vue';
export const commandConfig = reactive({
    show: false,
    content: [
        `
Microsoft Windows [版本 10.0.19045.2604]
(c) Microsoft Corporation。保留所有权利。
        `
    ] as Array<string>
})
export const setCommand = (content: string) => {
    if (!!content) {
        commandConfig.content.push(content)
    }

    commandConfig.show = true
}