import { currentShape } from '@/data/bus/shapes';
import { updateFile } from '@/api/service/utils';
import { useUploadFile } from '@/utils/file';
import { isMp4 } from '@/utils/reg';
/* 点击上传文件 */
// eslint-disable-next-line import/prefer-default-export
export const uploadVideo = async () => {
  const file = await useUploadFile();
  if (isMp4(file.name)) {
    try {
      const result = await updateFile(file);
      console.log(result.data.data);

      currentShape.value.src = result.data.data;
    } catch (error) {
      // console.log(error);
    }
  }
};
