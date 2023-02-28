import { currentShape } from './../../../store/static/shapes';
import { toBase64 } from './../../../hooks/file';
import { useUploadFile } from '@/hooks/file';
import { verifySuffix } from '@/utils/reg';
export const uploadFile = async () => {
    var file = await useUploadFile()
    var isImage = (verifySuffix(file.name))
    if (isImage) {
        var base64 = await toBase64(file)
        currentShape.value.src = base64
        currentShape.value.cacheSrc = base64
    }
}