import { reactive } from 'vue';
export const notepadConfig = reactive({
    show: false,
    content: "",
    title: "便捷记事本",
    to:""
})
/**
 * todo:
 *
 * */
export const showNotepad = (title: string, content: string) => {
    notepadConfig.show = true
    notepadConfig.title = title
    notepadConfig.content = content
}