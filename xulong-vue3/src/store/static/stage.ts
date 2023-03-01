import { ref, reactive, nextTick } from 'vue';
import { nanoid } from "nanoid"
import { IStage, IColor, IDeviceColor } from '@/interface/shape/IStage';
export const stageConfig = ref<IStage>({
    w: 240,
    h: 128,
    id: "",
    backgroundColor: IColor.WHITE,
    scale: 1.6,
    rotate: 0,
    draggable: false,
    showRule: true,
    customSize: false,
    showSubline: false,
    showSize: true,
    ghostHandle: false,
    deviceColor: IDeviceColor.BW,
    name: "模板标题",
    templateResolution: "",
    templateId: ""
})

/* 属性显示的模式，用于切换组件属性和画布属性 */
const COMPONENTS_MODE = false;
const STAGE_MODE = true
/* 更新父容器，不然拖拽出bug */
export const updateStage = ref(0)
export const viewMode = ref(STAGE_MODE)
/* 设成画布模式 */
export const setStageMode = () => {
    viewMode.value = STAGE_MODE;
}
/* 设成组件模式 */
export const setComponentMode = () => {
    viewMode.value = COMPONENTS_MODE;
}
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
        let size = 12 / stageConfig.value.scale;
        el.style.width = size + "px ";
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
/* 用于校正画布到中心位置 */
export let offsetDom = ref({
    left: 0,
    top: 0,
    dom: null
})

/**
 * todo: 设置子元素居中
 *
 * */
export const setChildCenter = () => {
    nextTick(() => {
        var parent = document.querySelector(".layout-content")
        if (!parent) return;
        var parentRect = parent.getBoundingClientRect();
        offsetDom.value.left = parentRect.width / 2 - stageConfig.value.w * stageConfig.value.scale / 2;
        offsetDom.value.top = parentRect.height / 2 - stageConfig.value.h * stageConfig.value.scale / 2;
    })
};

/* 设置画布大小尺寸 */
export const setStageSize = (w: number, h: number, scale: number) => {
    stageConfig.value.w = w
    stageConfig.value.h = h
    stageConfig.value.scale = Number(scale)
    setChildCenter()
    updateStage.value++
}

/* 计算合适的尺寸 */
export const setPerfectScale = () => {
    var parent = document.querySelector(".layout-content")
    if (!parent) return;
    var parentRect = parent.getBoundingClientRect();
    var wRatio = parentRect.width * .6;
    var hRatio = parentRect.height * .6
    var perfectSize = stageConfig.value.w > stageConfig.value.h ? wRatio : hRatio
    let ratio = perfectSize / stageConfig.value.w
    stageConfig.value.scale = ratio
    setChildCenter()
}
/* 画布的菜单 */
export const stageContextmenu = ref([
    {
        title: "显示标尺",
        exec: () => {
            console.log("显示标尺");
        },
        icon: "trash",
    },
    {
        title: "显示宽度",
        exec: () => {
        },
        icon: "trash",
    },
    {
        title: "辅助线",
        exec: () => {
        },
        icon: "trash",
    },
    {
        title: "画布设置",
        exec: () => {
        },
        icon: "trash",
        children: [
            {
                title: "尺寸自动适应",
                exec: () => {
                },
                icon: "trash",
            },
            {
                title: "原比例",
                exec: () => {
                },
                icon: "trash",
            },
            {
                title: "画布位置还原",
                exec: () => {
                },
                icon: "trash",
            },
        ]
    },

])