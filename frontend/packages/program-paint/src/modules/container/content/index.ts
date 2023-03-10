import { stageConfig } from '@/data/bus/stage';
import { shapeList } from '@/data/bus/shapes';
import { createImage } from '@/store/events/shape.create';
import { toBase64, toText } from '@/utils/file';
import { isImage } from '@/utils/reg';

/**
 * todo: 导入文件或者图片
 *
 * */
export const onDrop = async (e: DragEvent) => {
    e.preventDefault()
    /* 处理导入的文件 */
    if (!e.dataTransfer) return
    try {
        var templateFile = JSON.parse(e.dataTransfer.getData("template-data"))
        shapeList.value = templateFile.shapeList;
        stageConfig.value = templateFile.stage
    } catch (error) {

    }

    var files = e.dataTransfer.files
    /* 处理JSON */
    if (files.length == 1) {
        try {
            var file = files[0]
            var json = await toText(file)
            var data = JSON.parse(json)
            shapeList.value = data.shapeList || data.templateList;
            stageConfig.value = data.stage
        } catch (error) {
            console.log("没有导入正确的数据");
        }
    }
    Array.from(files).forEach(async (file) => {
        if (isImage(file.name)) {
            var src = await toBase64(file)
            createImage(src)
        }
    })

}