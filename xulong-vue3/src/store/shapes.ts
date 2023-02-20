import { ref } from 'vue';
import Konva from "konva"
import { Layer } from 'konva/lib/Layer';
import { Transformer } from 'konva/lib/shapes/Transformer';
import { Stage } from 'konva/lib/Stage';
import { NodeConfig } from 'konva/lib/Node';
import { rectConfig } from '@/store/shape.config';

/* 核心列表 */
export const shapeList = ref<Array<NodeConfig>>([])


/* 当前激活的绘图 */
export const currentShapeType = ref()

/* 当前选中的属性 */
export const currentStage = ref<Stage>()
export const currentLayer = ref<Layer>()
export const currentTransformer = ref<Transformer>()

/**
 * todo: 取消当前选中的图形
 *
 * */
export const cancleShapeType = () => {
    currentShapeType.value = ""
}

/**
 * todo: 创建矩形
 *
 * */
export const createRect = () => {
    var rect = new Konva.Rect(rectConfig);
    rect.on("mousedown", () => {
        currentTransformer.value?.nodes([rect])
    })
    currentLayer.value?.add(rect)

}