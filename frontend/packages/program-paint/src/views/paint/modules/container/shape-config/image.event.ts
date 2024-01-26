import { compressImage, ossRequest } from "@/api/service/utils";
import { currentShape } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { useUploadFile } from "@/utils/file";
import { isImage } from "@/utils/reg";
import OSS from "ali-oss";

export const compressImg = async (base64: string) => {
  const { w, h } = stageConfig.value;
  const { data: newBase64 } = await compressImage({
    str: base64,
    max: Math.max(w, h)
  });
  if (newBase64 !== currentShape.value.cacheSrc) {
    currentShape.value.src = newBase64;
    currentShape.value.cacheSrc = newBase64;
  }
};

export const uploadFile = async (accept: string) => {
  const file = await useUploadFile(accept);
  const { data: ossData } = await ossRequest();
  if (isImage(file.name)) {
    const ossConfig: OSS.Options = {
      accessKeyId: ossData.accessKeyId,
      accessKeySecret: ossData.accessKeySecret,
      region: ossData.region,
      bucket: ossData.bucket,
      stsToken: ossData.stsToken,
      secure: true
      // refreshSTSToken: async () => {
      //   const { data: info } = await ossRequest();
      //   return {
      //     accessKeyId: info.accessKeyId,
      //     accessKeySecret: info.accessKeySecret,
      //     stsToken: info.stsToken
      //   };
      // },
      // refreshSTSTokenInterval: 300000
    };
    const client = new OSS(ossConfig);
    const options: OSS.PutObjectOptions = {
      mime: "json",
      headers: {
        "Content-Type": "multipart/form-data; boundary=----WebKitFormBoundaryGTuMLzXcmYqWQYmv"
      }
    };
    try {
      const data = await client.put(file.name, file, options);
      console.log(data);

      currentShape.value.src = data.url;
    } catch (error) {
      console.log(error);
    }
  }
};
