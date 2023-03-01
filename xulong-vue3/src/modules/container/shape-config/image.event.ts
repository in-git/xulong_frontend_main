import { currentShape } from './../../../store/static/shapes';
import { toBase64 } from '../../../utils/file';
import { useUploadFile } from '@/utils/file';
import { isImage } from '@/utils/reg';
export const uploadFile = async () => {
    var file = await useUploadFile()
    if (isImage(file.name)) {
        var base64 = await toBase64(file)
        currentShape.value.src = base64
        currentShape.value.cacheSrc = base64
    }
}