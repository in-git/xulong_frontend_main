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
  return result ? t.value?.[result.label] : "";
};
