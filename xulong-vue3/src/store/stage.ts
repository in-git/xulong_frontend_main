import { IStage, IColor } from './../interface/IStage';
import { ref } from 'vue';
import { nanoid } from "nanoid"
export const stageConfig = ref<IStage>({
    w: 240,
    h: 128,
    id: nanoid(),
    "backgroundColor": IColor.WHITE,
    scale:1
})