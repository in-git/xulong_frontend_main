import translate from "@/hook/useTranslate";
import { IResponse, ITableResponse } from "@/interface/http/IAxios";
import { Message, TableColumnData } from "@arco-design/web-vue";

export const generateColumns = (columns: Array<any>) => {
  return columns.map((item) => {
    return {
      fixed: true,
      ellipsis: true,
      tooltip: true,
      align: "center",
      width: 100,
      slotName: item.dataIndex,
      ...item
    };
  });
};

export const resetForm = (form: any) => {
  // eslint-disable-next-line no-restricted-syntax, guard-for-in
  for (const key in form) {
    if (typeof form[key] === "string") {
      form[key] = "";
    }
    if (typeof form[key] === "number") {
      form[key] = 0;
    }
    if (typeof form[key] === "boolean") {
      form[key] = false;
    } else {
      form[key] = null;
    }
  }
};
/*
form:用于重置表单
*/
export const getResult = (res: IResponse<any> | ITableResponse<any>, list: any, form: any) => {
  if (res.code === 200) {
    Message.success(res.msg);
    // eslint-disable-next-line no-unused-expressions
    !!list && list();
    resetForm(form);
  } else {
    Message.warning(res.msg);
  }
};

export const resp = async (func: any, ...arg: any) => {
  const data = await func(...arg);
  if (data.code === 200) Message.success(data.msg);
  else {
    Message.warning(data.msg);
  }
};

export const formatColumns = (columns: TableColumnData[], moduleName = "") => {
  const t = translate(moduleName);
  return columns.map((e) => {
    e.ellipsis = true;
    e.tooltip = true;
    if (moduleName) {
      e.title = t.value[e.title as string] || e.title;
    }
    e.slotName = `${e.dataIndex}`;

    e.align = "center";
    if (!e.slotName) {
      e.slotName = e.dataIndex;
      e.tooltip = false;
    }
    return e;
  });
};
/* 翻译Options */
export const translateOptions = (options: any[], moduleName: string) => {
  const t = translate(moduleName);
  if (!options) return [];
  return options.map((e) => {
    e.label = t.value[e.label] || e.label;
    return e;
  });
};

type OptionParams = {
  options: any[];
  value: string;
  moduleName: string;
};
/* 获取label,且翻译options */
export const getOptionLabel = (config: OptionParams) => {
  const t = translate(config.moduleName);
  const result = config.options.find((e) => {
    if (e.value === config.value) {
      return e;
    }
    return undefined;
  });
  if (!t.value) {
    return result.label;
  }
  return result ? t.value[result.label] : "";
};
