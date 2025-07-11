import type { IQuery } from '@/api/config/types';

export function bytesToSize(bytes: number): string {
  const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB'];
  if (bytes === 0) return '0 Byte';
  const i = Math.floor(Math.log(bytes) / Math.log(1024));
  return `${(bytes / 1024 ** i).toFixed(2)} ${sizes[i]}`;
}
/* 获取精确域名 */
export const extractDomain = (url: string): string => {
  try {
    const domain = new URL(url).hostname;
    const parts = domain.split('.');
    if (parts.length > 2) {
      return parts.slice(-2).join('.');
    }
    return domain;
  } catch (error) {
    return url;
  }
};

export const convertParamsToFormat = (params: IQuery) => {
  let queryString = '';
  for (const key in params) {
    if (params.hasOwnProperty(key)) {
      const encodedKey = encodeURIComponent(`params[${key}]`);
      const encodedValue = encodeURIComponent(params[key]);
      queryString += `${encodedKey}=${encodedValue}&`;
    }
  }
  // 删除末尾的 "&" 符号
  queryString = queryString.slice(0, -1);
  return queryString;
};
/* 驼峰转下划线 */
export const toLine = (name: string) => {
  return name.replace(/([A-Z])/g, '_$1').toLowerCase();
};

/**
 * 翻译 Select 组件的 options 数据
 * @param options 原始选项数组，每个元素需包含 label 和 value
 * @param t 翻译函数，通常来自 vue-i18n 的 useI18n
 * @param prefix 翻译键前缀（可选）
 * @returns 翻译后的选项数组
 */
export function translateOptions<T extends { label: string; value: any }>(
  options: T[],
  t: (key: string) => string,
  prefix = '',
): T[] {
  return options.map(item => {
    const translationKey = prefix ? `${prefix}.${item.label}` : item.label;
    return {
      ...item,
      label: t(translationKey),
    };
  });
}
