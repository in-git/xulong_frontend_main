import { stageConfig } from './stage';
import { NodeConfig } from 'konva/lib/Node';
import { ShapeConfig } from 'konva/lib/Shape';
/**
 * todo:获取属性
 *
 * */
/* 需要通过方法将其居中显示 */
export let rectConfig: NodeConfig & ShapeConfig = {
    x: 10,
    y: 10,
    width: 40,
    height: 40,
    rotation: 0,
    scale: {
        x: 1,
        y: 1
    },
    draggable: true,
    visible: true,
    fill: "black",
    dragBoundFunc(this, pos) {
        var maxWidth = stageConfig.value.w
        var maxHeight = stageConfig.value.h
        let left = pos.x + this.width() * this.scaleX()
        let maxLeft = maxWidth - this.width() * this.scaleX()
        let bottom = pos.y + this.height() * this.scaleY()
        let maxTop = maxHeight - this.height() * this.scaleY()
        /* 顶部出界判断 */
        if (pos.y < 0) {
            return {
                y: 0,
                x: pos.x < 0 ? 0 : left >= maxWidth ? maxLeft : pos.x
            }

        }
        /* 左侧出界盘地暖 */
        if (pos.x < 0) {
            return {
                x: 0,
                y: pos.y < 0 ? 0 : bottom > maxHeight ? maxTop : pos.y
            }
        }
        /* 右上x点位 */
        if (left >= maxWidth) {
            return {
                x: maxLeft,
                y:bottom > maxHeight? maxTop:pos.y
            }
        }
        /* 左下点位 */
        if (bottom > maxHeight) {
            return {
                x: pos.x,
                y: maxTop
            }
        }

        return pos
    }
}
