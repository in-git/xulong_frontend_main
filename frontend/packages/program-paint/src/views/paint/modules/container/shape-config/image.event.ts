import { ossUpload } from "@/api/service/utils";
import { currentShape } from "@/data/bus/shapes";
import { useUploadFile } from "@/utils/file";
import { isImage } from "@/utils/reg";

// eslint-disable-next-line import/prefer-default-export
export const uploadFile = async (accept: string) => {
  const file = await useUploadFile(accept);
  if (isImage(file.name)) {
    try {
      // const data = await client.put(`/upload/common/${file.name}`, file, options);

      const data = await ossUpload(file, "/upload/common/");
      currentShape.value.cacheSrc = data.url;
      currentShape.value.src = data.url;
    } catch (error) {
      // console.log(error);
    }
  }
};
