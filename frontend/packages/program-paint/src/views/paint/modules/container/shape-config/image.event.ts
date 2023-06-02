import { compressImage } from "@/api/service/utils";
import { currentShape } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { toBase64 } from "@/utils/file";
import { useUploadFile } from "@/utils/file";
import { isImage } from "@/utils/reg";
import { Message } from "@arco-design/web-vue";

export const compressImg = async (base64: string) => {
  const { w, h } = stageConfig.value;
  const { data: newBase64 } = await compressImage({
    str: base64,
    max: Math.max(w, h),
  });
  currentShape.value.src = newBase64;
  currentShape.value.cacheSrc = newBase64;
  Message.success(
    `已被压缩至：${((newBase64.length / base64.length) * 100).toFixed(2)}%`
  );
};

export const uploadFile = async (accept: string) => {
  var file = await useUploadFile(accept);
  if (isImage(file.name)) {
    var base64 = await toBase64(file);
    compressImg(base64);
  }
};
