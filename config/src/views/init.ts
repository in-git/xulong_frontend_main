const localFiles = import.meta.glob('../data/**/*.json');
const extractDynamicPart = (path: string): string | null => {
  // 使用正则表达式匹配路径中的动态部分
  const match = path.match(/\/([^\/]+)\/[^\/]+\.json$/);

  // 如果匹配成功且存在动态部分
  if (match) {
    return match[1];
  }

  return null;
};

export const configList = ref<any[]>([]);

export const getLocalConfig = async () => {
  const promiseArr = Object.keys(localFiles).map(async e => {
    const json: any = await localFiles[e]();
    const key = extractDynamicPart(e);
    let data: Record<string, Object> = {
      refs: {},
      excelColumn: {},
    };

    if (e.includes('ref')) {
      data.refs = json.default;
    } else if (e.includes('excelColumn')) {
      data.excelColumn = json.default;
    }

    const target = configList.value.find(e => {
      if (e.value === key?.split('-')[1]) {
        return e;
      }
    });
    if (!target) {
      const [label, value] = key!.split('-');
      /* 不存在添加 */
      configList.value.push({
        label,
        data,
        value,
      });
    } else {
      /* 存在即更新 */
      ['refs', 'excelColumn'].forEach(e => {
        if (Object.keys(data[e]).length > 0) {
          target.data[e] = data[e];
        }
      });
    }
  });
  await Promise.all(promiseArr);
};
