import { ossUpload } from "@/api/service/utils";
import { currentShape } from "@/data/bus/shapes";
import { useUploadFile } from "@/utils/file";
import { isMp4 } from "@/utils/reg";
/* 点击上传文件 */
// eslint-disable-next-line import/prefer-default-export
export const uploadVideo = async () => {
  const videoFile = await useUploadFile("video/*");
  if (isMp4(videoFile.name)) {
    try {
      const data = await ossUpload(videoFile, "/upload/common/");
      // const result = await updateFile(videoFile);
      console.log(data.url);

      currentShape.value.src = data.url;
    } catch (error) {
      // console.log(error);
    }
  }
};
