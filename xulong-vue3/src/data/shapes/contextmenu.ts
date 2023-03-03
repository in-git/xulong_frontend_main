import { moveToTop, moveToBottom, moveUp, moveDown, deleteShapeById } from '@/store/events/shape.actions'
import { currentShape } from '@/store/static/shapes'
import { ref } from 'vue'

/* 组件的菜单 */
export const shapeContextmenu = ref([

    {
        title: "置顶",
        exec: () => {
            moveToTop(currentShape.value.z)
        },
        icon: "arrow-up-square",
    },
    {
        title: "置底",
        exec: () => {
            moveToBottom(currentShape.value.z)
        },
        icon: "arrow-down-square",
    },
    {
        title: "上移一层",
        exec: () => {
            moveUp(currentShape.value.z)
        },
        icon: "arrow-bar-up",
    },
    {
        title: "下移一层",
        exec: () => {
            moveDown(currentShape.value.z)
        },
        icon: "arrow-bar-down",
    },
    {
        title: "删除",
        exec: () => {
            deleteShapeById(currentShape.value.id)
        },
        icon: "trash",
    },
])