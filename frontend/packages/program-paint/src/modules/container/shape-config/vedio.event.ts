import { currentShape } from '@/data/bus/shapes';
import { updateFile } from '@/api/service/utils';
import { useUploadFile, toBase64 } from '@/utils/file'
import { isImage, isMp4 } from '@/utils/reg'
/* 点击上传文件 */
export const uploadVideo = async () => {
    var file = await useUploadFile()
    if (isMp4(file.name)) {
        try {
            var result = await updateFile(file)
            currentShape.value.src = result.data.data
            console.log(result.data.data);

        } catch (error) {
            console.log("error==",error);
        }

    }
};