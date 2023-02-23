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
    showSize:true
})
