export const copyText = (text: string) => {
  // 添加一个input元素放置需要的文本内容
  const copyContent = document.createElement('input');
  copyContent.value = text;
  document.body.appendChild(copyContent);
  // 选中并复制文本到剪切板
  copyContent.select();
  document.execCommand('copy');
  // 移除input元素
  document.body.removeChild(copyContent);
};

export const importImage = (src: string) => {
  return new URL(src, import.meta.url).href;
};

export const importAssets = (src: string) => {
  return importImage(`../assets/${src}`);
};

/**
 * 描述:过滤布尔值
 *  */
export const boolValue = (bool = true, truth = '', falsely = '') => {
  return bool ? truth : falsely;
};

export const formatDate = (time?: Date) => {
  const date = !time ? new Date() : new Date(time);
  const year = date.getFullYear();
  const month = date.getMonth() + 1; // 月份是从0开始的
  const day = date.getDate();
  const hour = date.getHours();
  const min = date.getMinutes();
  const sec = date.getSeconds();
  const newTime = `${year}-${month}-${day} ${hour}:${min}:${sec}`;
  return newTime;
};

export const getCurrentTime = () => {
  const now = new Date();
  const options: Intl.DateTimeFormatOptions = {
    hour12: false,
    hour: 'numeric',
    minute: 'numeric',
  };
  return now.toLocaleTimeString('zh-CN', options);
};

export const getCurrentDateTime = (): {
  time: string;
  date: string;
  week: string;
} => {
  const now = new Date();
  const month = now.getMonth() + 1;
  const date = now.getDate();
  const day = now.getDay();

  const time = getCurrentTime();
  const weekString = `星期${'日一二三四五六'[day]}`;

  return { time, date: `${month}月${date}日`, week: weekString };
};

export const getBooleanText = (bool: boolean) => {
  return bool ? '是' : '否';
};
