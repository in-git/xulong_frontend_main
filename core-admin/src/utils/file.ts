import { getTemplate } from "@/api/service/template/template";
import { downloadText } from "./utils";

export const useUploadFile = (accept?: string) => {
  const input = document.createElement("input");
  input.hidden = true;
  input.type = "file";
  input.accept = accept ?? "*";
  input.click();
  return new Promise<File>((res) => {
    input.onchange = () => {
      const { files } = input;
      if (files?.length === 1) {
        res(files[0]!);
      }
      input.remove();
    };
  });
};

export const toBase64 = (file: File) => {
  const reader = new FileReader();
  reader.readAsDataURL(file);
  return new Promise<string>((res) => {
    reader.onload = () => {
      res(reader.result as string);
    };
  });
};

export const toText = (file: File) => {
  const reader = new FileReader();
  reader.readAsText(file);
  return new Promise<string>((res) => {
    reader.onload = () => {
      res(reader.result as string);
    };
  });
};

// 判断的是否是JSON字符串
export const isJson = (str: string): boolean => {
  try {
    const obj = JSON.parse(str);
    // 等于这个条件说明就是JSON字符串 会返回true
    if (typeof obj === "object" && obj) {
      return true;
    }
    // 不是就返回false
    return false;
  } catch (e) {
    return false;
  }
};
export const base64toFile = (base64String: string, filename: string): File => {
  // 解码base64字符串
  const byteCharacters = atob(base64String);
  const byteNumbers = new Array(byteCharacters.length);

  for (let i = 0; i < byteCharacters.length; i++) {
    byteNumbers[i] = byteCharacters.charCodeAt(i);
  }
  const byteArray = new Uint8Array(byteNumbers);

  // 创建Blob对象
  const blob = new Blob([byteArray], { type: "application/octet-stream" });

  // 创建文件对象
  const file = new File([blob], filename, { type: "application/octet-stream" });

  return file;
};
/**
 * 安全解析包含大整数的 JSON 字符串
 * @param {string} jsonString - JSON 字符串
 * @returns {any} 解析后的对象，大整数会被转换为字符串
 */
export function safeJsonParse(jsonString: string) {
  // 使用 JSON.parse 的 reviver 函数递归处理每个值
  return JSON.parse(jsonString, (key, value) => {
    // 处理普通数字是否超出安全范围
    if (
      typeof value === "number" &&
      (value > Number.MAX_SAFE_INTEGER || value < Number.MIN_SAFE_INTEGER)
    ) {
      return value.toString();
    }

    // 处理嵌套结构中的大数（如科学计数法形式）
    if (typeof value === "string") {
      // 检测是否为可能的大数（科学计数法或超长数字）
      const isScientific = /^\d+\.\d+e\+\d+$/.test(value);
      const isLongNumber = /^\d{16,}$/.test(value);

      if (isScientific || isLongNumber) {
        try {
          const num = Number(value);
          // 检查转换后的数字是否超出安全范围
          if (num > Number.MAX_SAFE_INTEGER || num < Number.MIN_SAFE_INTEGER) {
            return value; // 保持为字符串
          }
        } catch (e) {
          return value; // 非数字字符串，直接返回
        }
      }
    }

    return value;
  });
}

/* 统一下载模板数据,传一个下载一个，传数组批量下载 */
export const downloadConfig = async (templateId: string | string[]) => {
  if (typeof templateId === "string" && templateId) {
    const { data } = await getTemplate(templateId);
    const parsedData = safeJsonParse(data.templateData);

    downloadText(JSON.stringify(parsedData), "config.json");
  }
};
