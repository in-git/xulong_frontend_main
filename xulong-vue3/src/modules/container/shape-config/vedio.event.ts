import { currentShape } from '@/data/bus/shapes'
import { useUploadFile, toBase64 } from '@/utils/file'
import { isImage } from '@/utils/reg'
/* 点击上传文件 */
export const uploadVideo =async () => {
    var file = await useUploadFile()

}