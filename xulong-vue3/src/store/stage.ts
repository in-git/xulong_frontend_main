import { ref, reactive } from 'vue';
import { nanoid } from "nanoid"
import { IStage, IColor } from '@/interface/shape/IStage';
export const stageConfig = ref<IStage>({
    w: 240,
    h: 128,
    id: nanoid(),
    backgroundColor: IColor.WHITE,
    scale: 1.6,
    rotate: 0,
    draggable: false,
    showRule: true,
    customSize: false,
    showSubline: false,
    showSize: true,
    ghostHandle: false,
})
/**
 * todo: 设置手柄大小
 *
 * */
export const setHandleScale = () => {
    /* 缩放手柄 */
    var handlers = document.querySelectorAll(
        ".handle-tl , .handle-tr , .handle-bl,.handle-br"
    );
    Array.from(handlers).forEach((dom) => {
        var el = dom as HTMLElement;
        let size = 12;
        if (12 / stageConfig.value.scale >= 12) {
            size = 12;
        } else {
            size = 12 / stageConfig.value.scale;
        }
        el.style.width = size + "px";
        el.style.height = size + "px";
    });
};


/* 隐藏手柄，主要用于框选 */
export const toggleHandle = (flag: boolean) => {
    /* 缩放手柄 */
    var handlers = document.querySelectorAll(
        ".handle-tl , .handle-tr , .handle-bl,.handle-br"
    );
    Array.from(handlers).forEach((dom) => {
        var el = dom as HTMLElement;
        el.style.opacity = flag ? "1" : "0"
    });
};

/* 镂空手柄 */
export const setGhostHandle = (flag: boolean) => {
    /* 缩放手柄 */
    var handlers = document.querySelectorAll(
        ".handle-tl , .handle-tr , .handle-bl,.handle-br"
    );
    Array.from(handlers).forEach((dom) => {
        var el = dom as HTMLElement;
        el.style.backgroundColor = flag ? 'transparent' : "var(--primary)"
    });
};

