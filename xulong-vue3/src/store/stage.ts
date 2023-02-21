import { ref } from 'vue';
import { nanoid } from "nanoid"
import { IStage, IColor } from '@/interface/shape/IStage';
export const stageConfig = ref<IStage>({
    w: 240,
    h: 128,
    id: nanoid(),
    backgroundColor: IColor.WHITE,
    scale: 1,
    isAdsorption: false,
    adsorbParent: true,
    /* 自定义校准线-列，元素拖动到这里会发生吸附 */
    adsorbCols: [],
    /* 自定义校准线-行 */
    adsorbRows: [],
    /* 是否显示实时参考线 */
    referenceLineVisible: true,
    /* 实时参考线的颜色 */
    referenceLineColor: "blue",
    rotate: 0,
    draggable: false,
    showRule: true
})